package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.states.Flight;
import it.polimi.ingsw.app.client.TUI.states.PreparingFlight;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.animation.Timeline;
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
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class ValidationController  extends GUIview implements Initializable {

    private static final int TILE_SIZE = 100;
    @FXML  Label validateLabel;

    @FXML private GridPane shipGrid;
    @FXML private HBox playerListBox;
    @FXML private ImageView shipBg;
    @FXML private StackPane shipPane;

    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game;

    public ValidationController(Client client, ModelUpdater model, PlayerColor color, Stage stage) {
        super(client);
        this.client=client;
        this.model=model;
        this.color=color;
        this.stage=stage;
        this.game=model.getGame();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
//        URL shipUrl;
//        if(game.isFirstFlight()){
//            // Background ship image
//            shipUrl = getClass().getResource(
//                    "/it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg"
//            );
//            if (shipUrl == null) {
//                throw new IllegalStateException("Ship image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg");
//            }
//
//        }else{
//            // Background ship image
//            shipUrl = getClass().getResource(
//                    "/it/polimi/ingsw/app/images/cardboard/cardboard-1b.jpg"
//            );
//            if (shipUrl == null) {
//                throw new IllegalStateException("Ship image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-1b.jpg");
//            }
//        }
//        shipBg.setImage(new Image(shipUrl.toExternalForm()));
//        shipBg.setPreserveRatio(true);
//        shipBg.fitWidthProperty().bind(shipPane.widthProperty().multiply(0.9));
//        shipBg.setMouseTransparent(true); // fondamentale per permettere il drag sulla griglia
//        shipBg.fitWidthProperty().bind(shipPane.widthProperty());
//        shipBg.fitHeightProperty().bind(shipPane.heightProperty());
//        shipBg.setPreserveRatio(false);

        shipGrid.prefWidthProperty().bind(shipBg.fitWidthProperty());
        shipGrid.prefHeightProperty().bind(shipBg.fitHeightProperty());
        shipGrid.setHgap(0);
        shipGrid.setVgap(0);
        shipGrid.setPadding(Insets.EMPTY);

        drawShip(color);
        refreshPlayerList();

        if(game.getPlayerFromColor(color).getValidShip()){
            waitState();
        }else{
            drawShip(color);
        }
    }

    private void drawShip(PlayerColor playerColor) {

        shipGrid.getChildren().clear();

        LightPlayer player = game.getPlayerFromColor(playerColor);
        var ship = player.getShip();
        var constraints = ship.getConstraints();

        boolean isValid=player.getValidShip();

        //validate
        Platform.runLater(() -> {
            if (isValid) {
                validateLabel.setText("Your ship is VALID. nice job bro");
                validateLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else {
                validateLabel.setText("Your ship is NOT valid. mhe job bro");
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

    public void display() {
        Platform.runLater(() -> {
                drawShip(color);
        });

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

    public View advance() {
        try {
            FXMLLoader loader;
            switch (game.getState()){
                    case PREPARING_FLIGHT -> {
                    loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/PreparingFlightView.fxml"));
                    loader.setControllerFactory(clazz-> {
                        if(clazz==PreparingFlightController.class){
                            return new PreparingFlightController(client,model,color,stage);
                        } else{
                            try {
                                return clazz.getDeclaredConstructor().newInstance();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                    });
                }
                case FLIGHT ->  {
                    loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/FlightView.fxml"));
                    loader.setControllerFactory(clazz-> {
                        if(clazz==FlightController.class){
                            return new FlightController(client,model,color,stage);
                        } else{
                            try {
                                return clazz.getDeclaredConstructor().newInstance();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                    });
                }
                default -> {return new PreparingFlightController(client,model,color,stage);}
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
    }

    public void waitState() {
        Platform.runLater(() -> {
            drawShip(color);
        });
    }



}
