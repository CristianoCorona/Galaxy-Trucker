package it.polimi.ingsw.app.client.GUI.controllers;

import com.fasterxml.jackson.annotation.JsonCreator;
import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;


import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Optional;
import java.util.ResourceBundle;

public class AssemblingController  extends GUIview implements Initializable {

    private static final int TILE_SIZE = 64;

    @FXML private Pane shipPane;
    @FXML private Button drawNextBtn;
    @FXML private Button rotateLeftBtn;
    @FXML private Button rotateRightBtn;
    @FXML private Button flipHourglassBtn;
    @FXML private Pane pickedComponentPane;
    @FXML private Pane sideSlot1;
    @FXML private Pane sideSlot2;
    @FXML private ScrollPane discardScroll;
    @FXML private FlowPane discardPane;
    @FXML private Pane flightboardPane;
    @FXML private HBox playerListBox;


    private ImageView flightboard;
    private ImageView shipBg;
    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game ;


//    public AssemblingController() {
//        super(null);
//    }
    public AssemblingController(Client client, ModelUpdater model, PlayerColor color, Stage stage) {
        super(client);
        this.client=client;
        this.model=model;
        this.color=color;
        this.stage=stage;
        this.game=model.getGame();
    }

    public void initContext(Client client , ModelUpdater model, PlayerColor color,Stage stage){
        this.client=client;
        this.model=model;
        this.stage=stage;
        this.color=color;
        this.game=model.getGame();
    }

    //metto qua le immagini? SI
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //ship
        // Background ship image
        URL shipUrl = getClass().getResource(
                "/it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg"
        );
        if (shipUrl == null) {
            throw new IllegalStateException("Ship image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg");
        }
        shipBg = new ImageView(new Image(shipUrl.toExternalForm()));

        shipBg.setPreserveRatio(true);
        shipBg.fitWidthProperty().bind(shipPane.widthProperty().multiply(0.9));

        shipPane.getChildren().add(shipBg);

        //controls
        drawNextBtn.setOnAction(e -> {
            try {
                client.pickSecretComponent(color);
            } catch (Exception ex) {
                displayException(ex);
            }
        });
        rotateLeftBtn.setOnAction(e -> client.rotatePickedLeft());
        rotateRightBtn.setOnAction(e -> client.rotatePickedRight());
        //flipHourglassBtn.setOnAction(e -> client.flipHourglass(color)); todo

        //flightboard
        URL fbUrl = getClass().getResource(
                "/it/polimi/ingsw/app/images/cardboard/cardboard-3.png"
        );
        if (fbUrl == null) {
            throw new IllegalStateException("Flightboard image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-3.png");
        }
        flightboard = new ImageView(new Image(fbUrl.toExternalForm()));
        flightboard.setPreserveRatio(true);
        flightboard.fitWidthProperty().bind(flightboardPane.widthProperty().multiply(0.15));
        flightboardPane.getChildren().add(flightboard);

        // drag & drop placeholders

        enableDrag(pickedComponentPane);
        enableDrag(sideSlot1);
        enableDrag(sideSlot2);
        enableDrag(discardPane);

        // player list
        refreshPlayerList();

        start_view();
    }

    @Override
    public View advance() {
        //todo: una volta finito assembling
        return null;
    }

    @Override
    public void display() {
        System.out.println("displaying assembling view for color: ");
        Platform.runLater(() -> {
            pickedComponentPane.getChildren().clear();
            LightComponent pick = model.getGame()
                    .getPlayerFromColor(color)
                    .getCurrentPick();
            if (pick != null) {
                addComponentToPane(pickedComponentPane, pick, 100);
            }
        });
    }

    @Override
    public void waitState() {
        //todo: rivedere se serve
    }

    @Override
    public void displayException(Exception e) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.initOwner(stage);
            alert.showAndWait();
        });
    }

    @Override
    public void handleInput(String input) {
        //come in login, non dovrebbe servire nella gui
    }

    @Override
    public void start_view() {
        Platform.runLater(() -> {
            drawShip();
            drawSideboard();
            drawDiscardPile();
        });
    }

    @Override
    public void handleException(Exception e) {
    }


    private void drawShip() {


    }
    private void drawSideboard() {
        sideSlot1.getChildren().clear();
        sideSlot2.getChildren().clear();
        ArrayList<Optional<LightComponent>> side = game.getPlayerFromColor(color)
                .getShip()
                .getSideboard();
        if (side.size() > 0 && side.get(0).isPresent()) {
            addComponentToPane(sideSlot1, side.get(0).get(), 80);
        }
        if (side.size() > 1 && side.get(1).isPresent()) {
            addComponentToPane(sideSlot2, side.get(1).get(), 80);
        }
    }

    private void drawDiscardPile() {
        discardPane.getChildren().clear();
        for (LightComponent c : game.getSeen_components()) {
            addComponentToPane(discardPane, c, 40);
        }
    }

    private void addComponentToPane(Pane pane, LightComponent comp, int size) {
        String fileName = String.format("GT-new_tiles_16_for web%d.jpg", comp.getComponentID());
        String resourcePath = "/it/polimi/ingsw/app/images/tiles/" +fileName;
        URL resourceUrl = getClass().getResource(resourcePath);
        System.out.println("IMMAGINE "+resourcePath +"->"+resourceUrl );
        if(resourceUrl==null){
            throw new IllegalStateException("Tile image not found: /it/polimi/ingsw/app/images/tiles/" + fileName);
        }

        Image img = new Image(resourceUrl.toExternalForm());
        ImageView iv=new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        pane.getChildren().add(iv);

        iv.setOnMouseClicked(e -> {
            // implement pick/drop logic here
        });
    }

    private void refreshPlayerList() {
        playerListBox.getChildren().clear();
        for (LightPlayer p : game.getActive_players()) {
            Circle token = new Circle(10, toFx(p.getColor()));
            Label name = new Label(p.getNickname());
            name.setStyle("-fx-text-fill: white; -fx-font-size:14px;");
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


    private void enableDrag(Pane target) {
        target.setOnDragOver(event -> {
            event.acceptTransferModes();
            event.consume();
        });
        target.setOnDragDropped(event -> {
            // TODO: handle drop logic
            event.setDropCompleted(true);
            event.consume();
        });
    }



}