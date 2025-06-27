package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightType;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class PreparingFlightController extends GUIview implements Initializable {
    private static final int TILE_SIZE = 100;

    @FXML
    Label validateLabel;

    @FXML private GridPane shipGrid;
    @FXML private HBox playerListBox;
    @FXML private ImageView shipBg;
    @FXML private StackPane shipPane;

    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game;
    public PreparingFlightController(Client client, ModelUpdater model, PlayerColor color, Stage stage) {
        super(client);
        this.client=client;
        this.model=model;
        this.color=color;
        this.stage=stage;
        this.game=model.getGame();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("PreparingFlightController");
        shipGrid.prefWidthProperty().bind(shipBg.fitWidthProperty());
        shipGrid.prefHeightProperty().bind(shipBg.fitHeightProperty());
        shipGrid.setHgap(0);
        shipGrid.setVgap(0);
        shipGrid.setPadding(Insets.EMPTY);

        drawShip(color);
    }

    private void drawShip(PlayerColor playerColor) {
        shipGrid.getChildren().clear();

        LightPlayer player = game.getPlayerFromColor(playerColor);
        var ship = player.getShip();
        var constraints = ship.getConstraints();

        Boolean isValid=player.getValidShip();
        Platform.runLater(() -> {
            if (isValid) {
                validateLabel.setText("Your ship is VALID. nice job bro");
                validateLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else {
                validateLabel.setText("Your ship is NOT valid. choose your slavers");
                validateLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            }
        });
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

                        if (playerColor.equals(this.color) && !game.getPlayerFromColor(color).getValidShip()) {
                            if (comp.get().getComponentCode().equals("Cab")) {
                                final int row = r;
                                final int col = c;
                                iv.setOnMouseClicked(e -> showCrewPopup(row, col));
                            }
                        }
                        shipGrid.add(iv, c, r);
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

    private void showCrewPopup(int row, int col) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Choose crewmates");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        Label label = new Label("Choose crewmate type:");
        Button humanBtn = new Button("Human");
        Button purpleBtn = new Button("Purple Alien");
        Button orangeBtn = new Button("Orange Alien");

        humanBtn.setOnAction(e -> {
            int type = Type.HUMAN.ordinal();
            try {
                client.addCrewmates(color,row, col,type);
            } catch (Exception ex) {
                displayException(ex);
            }
        });
        purpleBtn.setOnAction(e -> {
            int type = Type.PURPLE_ALIEN.ordinal();
            try {
                client.addCrewmates(color,row, col,type);
            } catch (Exception ex) {
                displayException(ex);
            }
        });
        orangeBtn.setOnAction(e -> {
            int type = Type.ORANGE_ALIEN.ordinal();
            try {
                client.addCrewmates(color,row, col,type);
            } catch (Exception ex) {
                displayException(ex);
            }
            popup.close();
        });

        layout.getChildren().addAll(label, humanBtn, purpleBtn, orangeBtn);
        popup.setScene(new Scene(layout));
        popup.show();
    }

    public View advance() {
        try {
            FXMLLoader loader;
            loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/FlightView.fxml"));
            loader.setControllerFactory(clazz-> {
                if(clazz==FlightController.class){
                    System.out.println("................");
                    return new FlightController(client,model,color,stage);
                } else{
                    try {
                        return clazz.getDeclaredConstructor().newInstance();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }

            });


            Parent root = loader.load();
            stage.getScene().setRoot(root);
            stage.getScene().setRoot(root);
            return loader.getController();

        } catch (Exception e) {
            e.printStackTrace();
            displayException(e);
            return this;
        }
    }

    public void waitState() {
        Platform.runLater(() -> {
            drawShip(color);
        });
    }
}
