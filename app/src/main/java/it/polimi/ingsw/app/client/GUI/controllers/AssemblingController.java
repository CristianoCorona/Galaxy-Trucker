package it.polimi.ingsw.app.client.GUI.controllers;

//import it.polimi.ingsw.app.client.GUI.GUIview;
//import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
//import it.polimi.ingsw.app.client.LightModel.game.LightGame;
//import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
//import it.polimi.ingsw.app.client.ModelUpdater;
//import it.polimi.ingsw.app.client.View;
//import it.polimi.ingsw.app.networking.Client;
//import it.polimi.ingsw.app.server.model.player.PlayerColor;
//
//import javafx.application.Platform;
//import javafx.fxml.FXML;
//import javafx.fxml.Initializable;
//import javafx.scene.control.Alert;
//import javafx.scene.image.Image;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.FlowPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.Pane;
//import javafx.scene.shape.Circle;
//import javafx.stage.Stage;
//
//
//import java.awt.*;
//import java.net.URL;
//import java.util.ArrayList;
//import java.util.Optional;
//import java.util.ResourceBundle;
//
//public class AssemblingController  extends GUIview implements Initializable {
//
//    private static final int TILE_SIZE = 64;
//
//    @FXML private Pane shipPane;
//    @FXML private Button drawNextBtn;
//    @FXML private Button rotateLeftBtn;
//    @FXML private Button rotateRightBtn;
//    @FXML private Button flipHourglassBtn;
//    @FXML private Pane pickedComponentPane;
//    @FXML private Pane sideSlot1;
//    @FXML private Pane sideSlot2;
//    @FXML private ScrollPane discardScroll;
//    @FXML private FlowPane discardPane;
//    @FXML private ImageView miniFlightBoard;
//    @FXML private HBox playerListBox;
//
//
//    private ImageView shipBg;
//    private PlayerColor color;
//    private ModelUpdater model;
//    private Stage stage;
//    LightGame game = model.getGame();
//
//    public AssemblingController(Client client, ModelUpdater model, PlayerColor color,Stage stage) {
//        super(client);
//        this.model = model;
//        this.color = color;
//        this.stage = stage;
//    }
//
//
//    //metto qua le immagini?
//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        //ship
//        URL urlShip = getClass().getResource("/it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg");
//
//        shipBg = new ImageView(new Image(urlShip.toExternalForm()));     //todo: da rivedere, ho copiato dall'internet :(
//
//        shipPane.getChildren().add(shipBg);
//
//        //controls
//        drawNextBtn.setOnAction(e -> client.pickSecretComponent(color));
//        rotateLeftBtn.setOnAction(e -> client.rotatePickedLeft());
//        rotateRightBtn.setOnAction(e -> client.rotatePickedRight());
//        flipHourglassBtn.setOnAction(e -> client.effect(color));
//
//        //flightboard
//        miniFlightBoard.setImage(new Image(
//                getClass().getResource(
//                        "/it/polimi/ingsw/app/images/cardboard/cardboard-3.png"
//                ).toExternalForm()
//        ));
//
//        // drag & drop placeholders
//        enableDrag(pickedComponentPane);
//        enableDrag(sideSlot1);
//        enableDrag(sideSlot2);
//        enableDrag(discardPane);
//
//        // player list
//        refreshPlayerList();
//    }
//
//    @Override
//    public View advance() {
//        //todo: una volta finito assembling
//        return null;
//    }
//
//    @Override
//    public void display() {
//        Platform.runLater(this::drawShip);
//    }
//
//    @Override
//    public void waitState() {
//        //todo: rivedere se serve
//    }
//
//    @Override
//    public void displayException(Exception e) {
//        Platform.runLater(() -> {
//            Alert alert = new Alert(Alert.AlertType.ERROR);
//            alert.setHeaderText(null);
//            alert.setContentText(e.getMessage());
//            alert.initOwner(stage);
//            alert.showAndWait();
//        });
//    }
//
//    @Override
//    public void handleInput(String input) {
//        //come in login, non dovrebbe servire nell agui
//    }
//
//    @Override
//    public void start_view() {
//        Platform.runLater(() -> {
//            drawShip();
//            drawSideboard();
//            drawDiscardPile();
//        });
//    }
//
//    @Override
//    public void handleException(Exception e) {
//    }
//
//
//    private void drawShip() {
//
//
//    }
//    private void drawSideboard() {
//        sideSlot1.getChildren().clear();
//        sideSlot2.getChildren().clear();
//        ArrayList<Optional<LightComponent>> side = game.getPlayerFromColor(color)
//                .getShip()
//                .getSideboard();
//        if (!side.isEmpty()) addComponentToPane(sideSlot1, side.get(0), 80);
//        if (side.size() > 1)  addComponentToPane(sideSlot2, side.get(1), 80);
//    }
//
//    private void drawDiscardPile() {
//        discardPane.getChildren().clear();
//        for (LightComponent c : game.getSeen_components()) {
//            addComponentToPane(discardPane, c, 40);
//        }
//    }
//
//    private void addComponentToPane(Pane pane, LightComponent comp, int size) {
//        ImageView iv = new ImageView(new Image(
//                getClass().getResource(
//                        "/it/polimi/ingsw/app/images/tiles/" + comp.getComponentID() + ".png"
//                ).toExternalForm()
//        ));
//        iv.setFitWidth(size);
//        iv.setFitHeight(size);
//        pane.getChildren().add(iv);
//        // optional: add click handler
//        iv.setOnMouseClicked(e -> {
//            // implement pick/drop logic here
//        });
//    }
//
//    private void refreshPlayerList() {
//        playerListBox.getChildren().clear();
//        for (LightPlayer p : game.getActive_players()) {
//            Circle token = new Circle(10, p.getColor().fxColor());
//            Label name = new Label(p.getNickname());
//            name.setStyle("-fx-text-fill: white; -fx-font-size:14px;");
//            HBox hb = new HBox(5, token, name);
//            playerListBox.getChildren().add(hb);
//        }
//    }
//
//    private void enableDrag(Pane target) {
//        target.setOnDragOver(event -> {
//            event.acceptTransferModes();
//            event.consume();
//        });
//        target.setOnDragDropped(event -> {
//            // TODO: handle drop logic
//            event.setDropCompleted(true);
//            event.consume();
//        });
//    }

//}