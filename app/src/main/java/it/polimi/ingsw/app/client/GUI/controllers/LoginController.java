package it.polimi.ingsw.app.client.GUI.controllers;


import it.polimi.ingsw.app.client.GUI.GUIview;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;


public class LoginController extends GUIview implements Initializable {

    @FXML private VBox nicknamePane,colorPane,joinPane,flightModePane;
    @FXML private TextField nicknameField ;
    @FXML private Button connectButton, colorButton, joinButton, createButton,firstFlightButton,intermediateFlightButton;
    @FXML private ComboBox<PlayerColor> colorCombo;
    @FXML private Label statusLabel, nicknameError;
    @FXML private Label lobbyGameTypeLabel;
    @FXML private ListView<String> playersListView;
    @FXML private VBox lobbyPane;
    @FXML private Button goButton;

    private String nickname;
    private PlayerColor color;
    private boolean createGame=false;
    private Stage stage;
    private boolean connected=false;

    public LoginController(Client client) {
        super(client);
    }

    @Override
    public void start_view() {
        nicknamePane.setVisible(true);
        nicknamePane.setManaged(true);
    }

    @Override
    public void display() {
        Platform.runLater(() -> {
            //nascondo le cose di login
            for (VBox p : List.of(nicknamePane, colorPane, joinPane, flightModePane)) {
                p.setVisible(false);
                p.setManaged(false);
            }


            lobbyPane.setVisible(true);
            lobbyPane.setManaged(true);

            // per aggiornare giocatori e tipo partita
            lobbyGameTypeLabel.setText("GameType: " + model.getGameType());
            playersListView.getItems().setAll(
                    model.getGame()
                            .getActive_players()
                            .stream()
                            .map(p -> p.getNickname())
                            .toList()
            );

            // go!!!!!!!!!!
            if (createGame) {
                statusLabel.setText("Game created! Click GO to start.");
                goButton.setVisible(true);
                goButton.setManaged(true);

                goButton.setOnAction(e -> {
                    try {
                        client.startGame();
                    } catch (Exception ex) {
                        displayException(ex);
                    }
                });
            } else {
                statusLabel.setText(
                        model.getHost().equals(nickname)
                                ? "Waiting for players to connect…"
                                : model.getHost() + " will start the game when ready."
                );
            }
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
        });
    }

    @Override
    public void displayException(Exception e) {
        Platform.runLater(()->{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.initOwner(stage);
            alert.showAndWait();

            if (!connected) {
                start_view();
            } else if (!createGame) {
                showColorStep();
            }  else {
                display();
            }

        });
    }

    private void showColorStep() {
        nicknamePane.setVisible(false);
        nicknamePane.setManaged(false);
        colorPane.setVisible(true);
        colorPane.setManaged(true);
        joinPane.setVisible(false);
        joinPane.setManaged(false);
        flightModePane.setVisible(false);
        flightModePane.setManaged(false);
        lobbyPane.setVisible(false);
        lobbyPane.setManaged(false);
    }

    @Override
    public void waitState() {       //todo: fare come in tui, mostra tipo partita, giocatori ecc
        statusLabel.setText("will start the game as soon as everyone's ready!");
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);

    }

    @Override
    public View advance() {
        try {
            // 1) Punto al tuo FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/it/polimi/ingsw/app/fxml/AssemblingView.fxml")
            );

            // 2) Creo il controller già completo (model != null)
            AssemblingController asmCtrl = new AssemblingController(
                    client,   // il Client in uso
                    model,    // il ModelUpdater già settato
                    color,    // il PlayerColor scelto
                    stage     // il tuo Stage
            );
            // Inietto il controller PRIMA del load
            loader.setController(asmCtrl);

            // 3) Carico l’FXML: initialize() gira su asmCtrl pienamente inizializzato
            Parent root = loader.load();

            // 4) Sostituisco la root della scena (swap Login → Assembling)
            stage.getScene().setRoot(root);

            // 5) Registro la nuova view sul client e lancio la UI
            client.view = asmCtrl;
            asmCtrl.start_view();
            return asmCtrl;

        } catch (IOException e) {
            e.printStackTrace();
            displayException(e);
            return this;
        }
    }

    @Override
    public void handleInput(String input) {
        //todo: non credo serva
    }

    @FXML
    public void initialize(URL url, ResourceBundle resourceBundle) {   //in teoria da lasciare, specifiche JavaFx per caricamento FXML
        lobbyPane.setVisible(false);
        lobbyPane.setManaged(false);
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
        goButton.setVisible(false);
        goButton.setManaged(false);
        //initialize color
        colorCombo.getItems().addAll(PlayerColor.values());

        //nickname
        connectButton.setOnAction(event -> {
            nicknameError.setText("");
            String nick = nicknameField.getText().trim();
            if(nick.isEmpty() || nick.length()>15){
                nicknameError.setText("Nickname must be between 1 and 15 characters");
                return;
            }
            nickname = nick;
            try{
                client.connect(client,nickname);
                connected=true;
                showColorPane();
            }catch(Exception e){
                displayException(e);
            }
        });

        //color
        colorButton.setOnAction(event->{
           color=colorCombo.getValue();
           if(color==null){
               return;
           }
           showJoinPane();
        });

        //join or create
        joinButton.setOnAction(event->{
            joinOrCreate();
        });
        createButton.setOnAction(event->{
            showFlightPane();
        });

        //if create->mode
        firstFlightButton.setOnAction(event -> {
            doCreateGame("FirstFlight");
            createGame=true;
        });
        intermediateFlightButton.setOnAction(event->{
            doCreateGame("IntermediateFlight");
            createGame=true;
        });

        Platform.runLater(this::start_view);        //metodo JavaFX che gestisce thread  (quando puoi esegui start_view())

        statusLabel.setVisible(false);
        statusLabel.setManaged(false);

    }

    private void showColorPane(){
        nicknamePane.setVisible(false);
        nicknamePane.setManaged(false);
        colorPane.setVisible(true);
        colorPane.setManaged(true);
    }
    private void showJoinPane(){
        colorPane.setVisible(false);
        colorPane.setManaged(false);
        joinPane.setVisible(true);
        joinPane.setManaged(true);
    }
    private void showFlightPane(){
        joinPane.setVisible(false);
        joinPane.setManaged(false);
        flightModePane.setVisible(true);
        flightModePane.setManaged(true);
    }

    public void joinOrCreate(){
        try{
            if(createGame){
                showFlightPane();
            }else{
                client.joinGame(nickname,color);
            }
        }catch(Exception e){
            e.printStackTrace();        //todo: si possono migliorare grafiche catch
        }
    }

    public void doCreateGame(String mode){
        try{
            client.createGame(mode,nickname,color);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public void initContext(Client client , ModelUpdater model, Stage stage){
        this.client=client;
        this.model=model;
        this.stage=stage;
    }
    public LoginController(){
        super(null);    //dava problemi, FXMLLoader è noioso lasciare
    }
    private void showWaiting() {
        statusLabel.setText("will start the game as soon as everyone's ready!\"");
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);

    }


}
