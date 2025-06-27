package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class FlightController extends GUIview implements Initializable {

    private static final int TILE_SIZE = 90;
    @FXML
    Label validateLabel;

    @FXML private GridPane shipGrid;
    @FXML private ImageView shipBg;
    @FXML private StackPane shipPane;
    @FXML private Button drawCardButton;
    @FXML private Label statusLabel;
    @FXML private Label statusLabel2;
    @FXML private StackPane flightboardContainer;
    @FXML private ImageView flightboardImage;
    @FXML private Pane flightboardPane;
    @FXML private HBox playerListBox;

    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game;
    public FlightController(Client client, ModelUpdater model, PlayerColor color, Stage stage) {
        super(client);
        this.client=client;
        this.model=model;
        this.color=color;
        this.stage=stage;
        this.game=model.getGame();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        shipBack();
        drawShip(color);

       drawFlightboard();
        ifLeader();
        flightboardPane.setScaleX(0.8);
        flightboardPane.setScaleY(0.8);
        shipPane.setScaleX(0.8);
        shipPane.setScaleY(0.8);
    }

    private void shipBack() {
        URL shipUrl = getClass().getResource(
                game.isFirstFlight()
                        ? "/it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg"
                        : "/it/polimi/ingsw/app/images/cardboard/cardboard-1b.jpg"
        );
        if (shipUrl == null) throw new IllegalStateException("Ship background not found");

        shipBg.setImage(new Image(shipUrl.toExternalForm()));
        shipBg.setPreserveRatio(false);
        shipBg.fitWidthProperty().bind(shipPane.widthProperty());
        shipBg.fitHeightProperty().bind(shipPane.heightProperty());

        shipGrid.prefWidthProperty().bind(shipBg.fitWidthProperty());
        shipGrid.prefHeightProperty().bind(shipBg.fitHeightProperty());
        shipGrid.setHgap(0);
        shipGrid.setVgap(0);
        shipGrid.setPadding(Insets.EMPTY);

        refreshPlayerList();
    }



    private void drawShip(PlayerColor playerColor) {

        shipGrid.getChildren().clear();

        LightPlayer player = game.getPlayerFromColor(playerColor);
        var ship = player.getShip();
        var constraints = ship.getConstraints();

        boolean isValid=player.getValidShip();

        //central component
        String centerTilePath = switch (playerColor) {
            case RED -> "GT-new_tiles_16_for web52.jpg";
            case GREEN -> "GT-new_tiles_16_for web34.jpg";
            case BLUE -> "GT-new_tiles_16_for web33.jpg";
            case YELLOW -> "GT-new_tiles_16_for web61.jpg";
        };
        URL centralurl = getClass().getResource("/it/polimi/ingsw/app/images/central_tiles/" + centerTilePath);
        if (centralurl != null) {
            ImageView iv = new ImageView(new Image(centralurl.toExternalForm()));
            iv.setFitWidth(TILE_SIZE);
            iv.setFitHeight(TILE_SIZE);
            iv.setPreserveRatio(true);
            shipGrid.add(iv, 3, 2);
        }

        for (int r = 0; r < ship.getGridColLength(); r++) {
            for (int c = 0; c < ship.getGridRowLength(); c++) {

                if (constraints[r][c]) {
                    Region cell = new Region();
                    cell.setPrefSize(TILE_SIZE, TILE_SIZE);
                    cell.setStyle("-fx-border-color: green; -fx-border-width: 1;");
                    shipGrid.add(cell, c, r);
                    Optional<LightComponent> comp = ship.getComponent(r, c);
                    if (comp.isPresent() && comp.get().getComponentID() != -1) {
                        ImageView iv = createComponentImageView(comp.get().getComponentID() + ".jpg");
                        iv.setFitWidth(TILE_SIZE);
                        iv.setFitHeight(TILE_SIZE);
                        iv.setRotate(comp.get().getRotationAngle());
                        int row=r;
                        int col=c;
                        if(playerColor.equals(this.color) && !isValid){
                            iv.setOnMouseClicked((event) -> {
                                try {
                                    client.destroyComponent(color,row,col);
                                } catch (Exception e) {
                                    displayException(e);
                                }
                            });
                        }
                        shipGrid.add(iv, col, row);
                    }
                }
            }
        }
    }

    private ImageView createComponentImageView(String filename) {
        URL url = getClass().getResource("/it/polimi/ingsw/app/images/tiles/" + filename);
        if (url == null) throw new IllegalStateException("Component image not found: " + filename);
        ImageView iv = new ImageView(new Image(url.toExternalForm()));
        iv.setFitWidth(TILE_SIZE);
        iv.setFitHeight(TILE_SIZE);
        iv.setPreserveRatio(true);
        return iv;
    }

    private void ifLeader() {
        PlayerColor leader = game.getLeaderColor();
        if (color.equals(leader)) {
            drawCardButton.setVisible(true);
            statusLabel.setText("You are the leader! Click to draw a card.");
        } else {
            drawCardButton.setVisible(false);
            statusLabel.setText("Waiting for leader to draw a card...");
        }
    }

    private void drawFlightboard() {

        flightboardPane.getChildren().clear();

        URL fbUrl;
        if(game.isFirstFlight()){
            fbUrl = getClass().getResource(
                    "/it/polimi/ingsw/app/images/cardboard/cardboard-3.png"
            );
            if (fbUrl == null) {
                throw new IllegalStateException("Flightboard image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-3.png");
            }
        }else{
            fbUrl = getClass().getResource(
                    "/it/polimi/ingsw/app/images/cardboard/cardboard-5.png"
            );
            if (fbUrl == null) {
                throw new IllegalStateException("Flightboard image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-5.png");
            }
        }

        ImageView board = new ImageView(new Image(fbUrl.toExternalForm()));
                board.fitHeightProperty().bind(flightboardPane.widthProperty());
        board.fitWidthProperty().bind(flightboardPane.heightProperty());
        board.setMouseTransparent(true);
        flightboardPane.getChildren().add(board);

        // 2. Coordinate dei 16 triangoli in senso orario (base 985x546)
        double[][] slots;
        if(game.isFirstFlight()){
            slots = new double[][] {
                    {0.697, 0.131},  // 1
                    {0.772, 0.175},  // 2
                    {0.829, 0.234},  // 3
                    {0.875, 0.308},  // 4
                    {0.905, 0.390},  // 5
                    {0.915, 0.472},  // 6
                    {0.900, 0.550},  // 7
                    {0.865, 0.623},  // 8
                    {0.805, 0.675},  // 9
                    {0.730, 0.707},  // 10
                    {0.650, 0.720},  // 11
                    {0.570, 0.705},  // 12
                    {0.495, 0.665},  // 13
                    {0.430, 0.610},  // 14
                    {0.385, 0.540},  // 15
                    {0.365, 0.450},  // 16
                    {0.370, 0.360},  // 17
                    {0.400, 0.270},  // 18
            };
        }else{
            ;
            slots = new double[][] {
                    {0.610, 0.402},
                    {0.552, 0.346},
                    {0.496, 0.341},
                    {0.436, 0.340},
                    {0.382, 0.362},
                    {0.337, 0.393},
                    {0.278, 0.437},
                    {0.225, 0.515},
                    {0.186, 0.665},
                    {0.186, 0.823},
                    {0.218, 0.950},
                    {0.268, 1.073},
                    {0.319, 1.104},
                    {0.384, 1.125},
                    {0.438, 1.153},
                    {0.500, 1.156},
                    {0.548, 1.147},
                    {0.603, 1.113},
                    {0.669, 1.064},
                    {0.725, 0.965},
                    {0.763, 0.855},
                    {0.761, 0.684},
                    {0.725, 0.548},
                    {0.679, 0.474}
            };
        }


        // 3. Disegna i cerchi sulle caselle
        for (int i = 0; i < slots.length; i++) {
            double relX = slots[i][0] / 985.0;
            double relY = slots[i][1] / 546.0;

            Circle dot = new Circle(10, Color.color(1, 1, 1, 0.6));
            dot.setStroke(Color.BLACK);
            dot.setStrokeWidth(2);
            dot.setMouseTransparent(false); // Serve se vuoi che sia cliccabile

            int index = i;
            dot.layoutXProperty().bind(flightboardPane.widthProperty().multiply(relX));
            dot.layoutYProperty().bind(flightboardPane.heightProperty().multiply(relY));


            flightboardPane.getChildren().add(dot);
        }
        for (LightPlayer player : game.getActive_players()) {
            int position = player.getRocket().getPosition(); // posizione del giocatore
            PlayerColor color = player.getColor();

            // path immagine razzo (es: rocket-red.png)
            String fileName = switch (color) {
                case RED -> "red.png";
                case BLUE -> "blue.png";
                case GREEN -> "green.png";
                case YELLOW -> "yellow.png";
            };
            URL urlRocket = getClass().getResource("/it/polimi/ingsw/app/images/generic/" + fileName);
            if (urlRocket == null) continue;

            ImageView rocket = new ImageView(new Image(urlRocket.toExternalForm()));
            rocket.setFitWidth(40);
            rocket.setFitHeight(40);
            rocket.setPreserveRatio(true);

            double x = slots[position][0] / 985.0;
            double y = slots[position][1] / 546.0;
            rocket.layoutXProperty().bind(flightboardPane.widthProperty().multiply(x));
            rocket.layoutYProperty().bind(flightboardPane.heightProperty().multiply(y));

            flightboardPane.getChildren().add(rocket);
        }
    }

    @FXML
    private void handleDrawCard() {
        try {
            client.drawCard(color);
        } catch (Exception e) {
            displayException(e);
        }
    }

    public View advance() {
        try {
            FXMLLoader loader;
            switch (game.getState()){
                case RESOLVING_CARD -> {
                    loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/resolvingCardView.fxml"));
                    loader.setControllerFactory(clazz-> {
                        if(clazz==ResolvingCardController.class){
                            return new ResolvingCardController(client,model,color,stage);
                        } else{
                            try {
                                return clazz.getDeclaredConstructor().newInstance();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                    });

                }
                case ENDGAME-> {
                    loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/EndGameView.fxml"));
                    loader.setControllerFactory(clazz-> {
                        if(clazz==EndgameController.class){
                            return new EndgameController(client,model,color,stage);
                        } else{
                            try {
                                return clazz.getDeclaredConstructor().newInstance();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                    });
                }

                default -> {return new EndgameController(client,model,color,stage);}
            }
            Parent root = loader.load();
            stage.getScene().setRoot(root);
            stage.getScene().setRoot(root);
            return loader.getController();

        } catch (Exception e) {
            e.printStackTrace();
            displayException(e);
            return this;
        }
//        return null;
    }

    private void refreshPlayerList() {
        playerListBox.getChildren().clear();
        for (LightPlayer p : game.getActive_players()) {
            Circle token = new Circle(10, toFx(p.getColor()));
            Label name = new Label(p.getNickname());
            name.setStyle("-fx-text-fill: white; -fx-font-size:14px;");
            name.setOnMouseClicked(e -> {drawShip(p.getColor());});
            HBox hb = new HBox(5, token, name);
            playerListBox.getChildren().add(hb);
        }
    }
    private javafx.scene.paint.Color toFx(PlayerColor pc) {
        return switch(pc) {
            case RED    -> javafx.scene.paint.Color.CRIMSON;
            case GREEN  -> javafx.scene.paint.Color.LIMEGREEN;
            case BLUE   -> javafx.scene.paint.Color.DODGERBLUE;
            case YELLOW -> javafx.scene.paint.Color.GOLD;
        };
    }


}
