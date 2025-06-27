package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.states.Flight;
import it.polimi.ingsw.app.client.TUI.states.PreparingFlight;
import it.polimi.ingsw.app.client.TUI.states.Validation;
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
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.io.IOException;
import java.net.URL;
import java.util.*;

public class AssemblingController  extends GUIview implements Initializable {

    private static final int TILE_SIZE = 100;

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
    @FXML private StackPane shipPane;
    @FXML private GridPane shipGrid;
    @FXML private ImageView shipBg;
    @FXML private Label timerLabel;
    @FXML private Button deckAButton;
    @FXML private Button deckBButton;
    @FXML private Button deckCButton;
    private VBox flightboardChoiceBox;

    private ImageView flightboard;
    private Timeline timer;
    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game ;
    private boolean done;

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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //ship
        //per posizioni corrette
        int rows=game.getPlayerFromColor(color).getShip().getGridRowLength();
        int cols=game.getPlayerFromColor(color).getShip().getGridColLength();

        URL shipUrl;
        if(game.isFirstFlight()){
            // Background ship image
            shipUrl = getClass().getResource(
                    "/it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg"
            );
            if (shipUrl == null) {
                throw new IllegalStateException("Ship image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-1.jpg");
            }

        }else{
            // Background ship image
            shipUrl = getClass().getResource(
                    "/it/polimi/ingsw/app/images/cardboard/cardboard-1b.jpg"
            );
            if (shipUrl == null) {
                throw new IllegalStateException("Ship image not found: /it/polimi/ingsw/app/images/cardboard/cardboard-1b.jpg");
            }
        }

        shipBg.setImage(new Image(shipUrl.toExternalForm()));
        shipBg.setPreserveRatio(true);
        shipBg.fitWidthProperty().bind(shipPane.widthProperty().multiply(0.999));
        shipBg.setMouseTransparent(true); // fondamentale per permettere il drag sulla griglia

        shipGrid.prefWidthProperty().bind(shipBg.fitWidthProperty());
        shipGrid.prefHeightProperty().bind(shipBg.fitHeightProperty());
        //shipGrid.setGridLinesVisible(true);

        enableGridDrop();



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


        flipHourglassBtn.setOnAction(e -> {
            try {
                client.flipHourglass(color);
            } catch (IOException ex) {
                displayException(ex);
            }
        });

        //flightboard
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

        flightboard = new ImageView(new Image(fbUrl.toExternalForm()));
        flightboard.setPreserveRatio(true);
        flightboard.fitWidthProperty().bind(flightboardPane.widthProperty().multiply(0.95));
        flightboardPane.setPrefSize(200, 120);
        flightboardPane.getChildren().add(flightboard);

        flightboard.setOnMouseClicked(e -> {
            placeRocket();
        });
        // player list
        refreshPlayerList();


        //timer
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> updateTimer()));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
        if(!game.isFirstFlight()){
            deckAButton.setOnAction(e -> showDeck(1));
            deckBButton.setOnAction(e -> showDeck(2));
            deckCButton.setOnAction(e -> showDeck(0));

        }


        // drag & drop placeholders

        enableDrag(pickedComponentPane);
        enableDrag(sideSlot1);
        enableDrag(sideSlot2);
        enableDrag(discardPane);

        start_view();
    }

    private void placeRocket(){

        Stage popupStage = new Stage();
        popupStage.initOwner(stage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Choose starting position");
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        Label title = new Label("Choose starting position");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        for(int i=0;i<4;i++){
            int idx=i+1;
            Button btn = new Button("Position "+idx);
            btn.setPrefSize(120, 120);
            btn.setOnAction(e -> {
                try {
                    client.placeRocket(color,idx);
                    done=true;
                } catch (Exception ex) {
                    displayException(ex);
                }
                popupStage.close();
            });
            buttons.getChildren().add(btn);

        }
        layout.getChildren().addAll(title, buttons);

        Scene scene = new Scene(layout);
        popupStage.setScene(scene);
        popupStage.show();
    }

    private void updateTimer() {
        int seconds = game.getHourGlass().getRemainingTime();
        Platform.runLater(() -> timerLabel.setText("Time left: " + seconds + "s"));
    }

    @Override
    public View advance() {
        try {
            FXMLLoader loader;
            switch (game.getState()){
                case VALIDATION -> {
                    loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/ValidationView.fxml"));
                    loader.setControllerFactory(clazz-> {
                        if(clazz==ValidationController.class){
                            return new ValidationController(client,model,color,stage);
                        } else{
                            try {
                                return clazz.getDeclaredConstructor().newInstance();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }

                    });

                }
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
                default -> {return new ValidationController(client,model,color,stage);}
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

    @Override
    public void display() {
        Platform.runLater(() -> {
            if(done){
                waitState();
                return;
            }
            drawShip(color);
            drawSideboard();
            drawDiscardPile();
            pickedComponentPane.getChildren().clear();

            LightComponent pick = model.getGame()
                    .getPlayerFromColor(color)
                    .getCurrentPick();

            if (pick != null) {
                addComponentToPane(pickedComponentPane, pick, 100);
            }

            if(!game.isFirstFlight()) {
                List<LightCard> deck = game.getPlayerFromColor(color).getScryDeck();
                if (deck != null) {
                    Iterator<LightCard> cardIterator = deck.iterator();

                    Stage popup = new Stage();
                    VBox layout = new VBox(10);
                    layout.setPadding(new Insets(10));
                    layout.setAlignment(Pos.CENTER);

                    ImageView cardImage = new ImageView();
                    cardImage.setFitWidth(200);
                    cardImage.setFitHeight(300);
                    Button nextBtn = new Button("Next card");
                    layout.getChildren().addAll(cardImage, nextBtn);

                    nextBtn.setOnAction(e -> {
                        if (cardIterator.hasNext()) {

                            LightCard card = cardIterator.next();
                            System.out.println("....." + card.getImage());

                            URL url = getClass().getResource("/it/polimi/ingsw/app/images/cards/" + card.getImage());

                            cardImage.setImage(new Image(url.toString()));
                        } else {
                            try {
                                client.stopScrying(color);
                            } catch (Exception ex) {
                                displayException(ex);
                            }
                            popup.close();
                        }
                    });
                    nextBtn.fire();
                    popup.setScene(new Scene(layout));
                    popup.initOwner(stage);
                    popup.show();
                }
            }

        });

    }

    @Override
    public void waitState() {
        Platform.runLater(() -> {
            // nope assembly
            drawNextBtn.setDisable(true);
            rotateLeftBtn.setDisable(true);
            rotateRightBtn.setDisable(true);

            // nope deck
            deckAButton.setDisable(true);
            deckBButton.setDisable(true);
            deckCButton.setDisable(true);

            // nope drag and drop
            pickedComponentPane.setDisable(true);
            sideSlot1.setDisable(true);
            sideSlot2.setDisable(true);
            discardPane.setDisable(true);
            shipGrid.setDisable(true);

            //nope flightboard
            flightboard.setDisable(true);
            flightboardChoiceBox.setDisable(true);
            flightboardPane.setDisable(true);

            // hourgGlass
            flipHourglassBtn.setDisable(false);
        });
    }

    @Override
    public void displayException(Exception e) {

            Platform.runLater(()->{
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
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
            drawShip(color);
            drawSideboard();
            drawDiscardPile();
        });
    }

    @Override
    public void handleException(Exception e) {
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

    private void drawShip(PlayerColor playerColor) {

        shipGrid.getChildren().clear();

        LightPlayer player = game.getPlayerFromColor(playerColor);
        var ship = player.getShip();
        var constraints = ship.getConstraints();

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
                        shipGrid.add(iv, c, r);
                    }
                }
            }
        }
    }

    private void drawSideboard(){
        sideSlot1.getChildren().clear();
        sideSlot2.getChildren().clear();

        ArrayList<Optional<LightComponent>> side = game.getPlayerFromColor(color).getShip().getSideboard();

        setupSideSlot(sideSlot1, side.size() > 0 ? side.get(0) : Optional.empty(), 0);
        setupSideSlot(sideSlot2, side.size() > 1 ? side.get(1) : Optional.empty(), 1);
    }

    private void setupSideSlot(Pane slot, Optional<LightComponent> maybeComp, int index) {
        slot.getChildren().clear();

        LightComponent currentPick = model.getGame().getPlayerFromColor(color).getCurrentPick();

        if (maybeComp.isPresent()) {
            LightComponent comp = maybeComp.get();
            addComponentToPane(slot, comp, 80);

            // Se non ho già un componente in mano, posso trascinarlo verso pickedComponentPane
            slot.getChildren().get(0).setOnDragDetected(event -> {
                if (currentPick == null) {
                    Dragboard db = slot.getChildren().get(0).startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString("SIDEBOARD_" + index);
                    db.setContent(content);
                }
                event.consume();
            });

        } else {
            // Se lo slot è vuoto, ma ho un componente da mettere
            slot.setOnDragOver(event -> {
                if (currentPick != null) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });

            slot.setOnDragDropped(event -> {
                if (currentPick != null) {
                    try {
                        client.componentToSideboard(color);
                        event.setDropCompleted(true);
                    } catch (IOException e) {
                        displayException(e);
                        event.setDropCompleted(false);
                    }
                } else {
                    event.setDropCompleted(false);
                }
                event.consume();
            });
        }
    }



    private void drawDiscardPile() {
        discardPane.getChildren().clear();
        for (LightComponent c : game.getSeen_components()) {
            addComponentToPane(discardPane, c, 40);
        }
    }

    private void addComponentToPane(Pane pane, LightComponent comp, int size) {
        String fileName = String.format("%d.jpg", comp.getComponentID());
        String resourcePath = "/it/polimi/ingsw/app/images/tiles/" +fileName;
        URL resourceUrl = getClass().getResource(resourcePath);
        if(resourceUrl==null){
            throw new IllegalStateException("Tile image not found");
        }

        Image img = new Image(resourceUrl.toExternalForm());
        ImageView iv=new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);

        //rotation
        iv.setRotate(comp.getRotationAngle());

        pane.getChildren().add(iv);

        //drag
        iv.setOnDragDetected(event -> {
            Dragboard db = iv.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();

            // DRAG TYPE in base al target
            if (pane == discardPane) {
                int index = game.getSeen_components().indexOf(comp);
                content.putString("DISCARD_" + index);
            } else {
                content.putString("COMPONENT_" + comp.getComponentID());
            }

            db.setContent(content);
            event.consume();
        });




    }

    private void enableDrag(Pane target) {
        target.setOnDragOver(event -> {
            Dragboard db = event.getDragboard();
            if(db.hasString()){
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        pickedComponentPane.setOnDragOver(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasString() && (db.getString().startsWith("SIDEBOARD_") || db.getString().startsWith("DISCARD_"))) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        pickedComponentPane.setOnDragDropped(event -> {


            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString()) {
                String val = db.getString();

                if (val.startsWith("SIDEBOARD_")) {
                    int index = Integer.parseInt(val.substring("SIDEBOARD_".length()));
                    try {
                        client.componentFromSideboard(color, index); // aggiorna currentPick
                        success = true;
                    } catch (IOException e) {
                        displayException(e);
                    }
                }else if(val.startsWith("DISCARD_")){
                    int index=Integer.parseInt(val.substring("DISCARD_".length()));
                    try {
                        client.pickSeenComponent(color, index);
                        success = true;
                    } catch (IOException e) {
                        displayException(e);
                    }
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });

        discardPane.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString() && db.getString().startsWith("COMPONENT_")) {
                try {
                    client.discartComponent(color);
                    success = true;
                } catch (IOException e) {
                    displayException(e);
                }

            }

            event.setDropCompleted(success);
            event.consume();
        });

        sideSlot1.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString()) {
                String val = db.getString();

                if (val.startsWith("SIDESLOT1_")) {
                    int index = Integer.parseInt(val.substring("SIDESLOT1_".length()));
                    try {
                        client.componentFromSideboard(color, index);
                        success = true;
                    } catch (IOException e) {
                        displayException(e);
                    }
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });

        sideSlot1.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString()) {
                String val = db.getString();

                if (val.startsWith("SIDESLOT2_")) {
                    int index = Integer.parseInt(val.substring("SIDESLOT2_".length()));
                    try {
                        client.componentFromSideboard(color, index);
                        success = true;
                    } catch (IOException e) {
                        displayException(e);
                    }
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });
    }

    private void enableGridDrop() {
        shipGrid.setOnDragOver(event -> {
            if (event.getGestureSource() != shipGrid && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });

        shipGrid.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString() && db.getString().startsWith("COMPONENT_")) {
                Point2D gridCoords = shipGrid.sceneToLocal(event.getSceneX(), event.getSceneY());
                double x = gridCoords.getX();
                double y = gridCoords.getY();

                int col = (int) (x / shipGrid.getWidth() * shipGrid.getColumnConstraints().size());
                int row = (int) (y / shipGrid.getHeight() * shipGrid.getRowConstraints().size());

                boolean[][] cons = game.getPlayerFromColor(color).getShip().getConstraints();

                if(row >= 0 && row<cons.length && col >= 0 && col<cons[0].length) {
                    try {
                        client.weldComponent(color, row, col, model.getGame().getPlayerFromColor(color).getCurrentPick().getOrientation());
                        success = true;
                    } catch (IOException e) {
                        displayException(e);
                    }
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });

        discardPane.setOnDragOver(event -> {
            if (event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        discardPane.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString()) {
                try {
                    client.discartComponent(color);
                    success = true;
                } catch (IOException e) {
                    displayException(e);
                }

            }

            event.setDropCompleted(success);
            event.consume();
        });

        sideSlot1.setOnDragOver(event -> {
            if (event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        sideSlot1.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString() && db.getString().startsWith("SIDDESLOT1_")) {

                try {
                    client.componentToSideboard(color);
                    success = true;
                } catch (IOException e) {
                    displayException(e);
                }

            }

            event.setDropCompleted(success);
            event.consume();
        });

        sideSlot2.setOnDragOver(event -> {
            if (event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        sideSlot2.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString() && db.getString().startsWith("SIDDESLOT2_")) {

                try {
                    client.componentToSideboard(color);
                    success = true;
                } catch (IOException e) {
                    displayException(e);
                }

            }

            event.setDropCompleted(success);
            event.consume();
        });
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

    private void showDeck(int i) {
        Platform.runLater(()-> {
            Optional<List<LightCard>> deckOpt = null;
            try {
                client.scryDeck(color, i);
            } catch (IOException e) {
                displayException(e);
            }
        });

    }
}

