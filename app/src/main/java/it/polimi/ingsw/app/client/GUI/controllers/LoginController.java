package it.polimi.ingsw.app.client.GUI.controllers;


import it.polimi.ingsw.app.client.GUI.models.LoginModel;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.states.Assembling;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;


public class LoginController extends View implements Initializable {

    @FXML private VBox nicknamePane,colorPane,joinPane,flightModePane;
    @FXML private TextField nicknameField;
    @FXML private Button connectButton, colorButton, joinButton, createButton,firstFlightButton,intermediateFlightButton;
    @FXML private ComboBox<PlayerColor> colorCombo;
    @FXML private Label statusLabel, nicknameError;

    private String nickname;
    private PlayerColor color;
    private boolean createGame;
    private Stage stage;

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
        Platform.runLater(()->{
                //todo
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
        });
    }

    @Override
    public void waitState() {
        //todo
    }

    @Override
    public View advance() {
        return new Assembling(model,color,client);
    }

    @Override
    public void handleInput(String input) {
        //todo: non credo serva
    }

    @FXML
    public void initialize(URL url, ResourceBundle resourceBundle) {   //in teoria da lasciare, specifiche JavaFx per caricamento FXML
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
            createGame=false;
            joinOrCreate();
        });
        createButton.setOnAction(event->{
            createGame=true;
            showFlightPane();
        });

        //if create->mode
        firstFlightButton.setOnAction(event -> {
            doCreateGame("FirstFlight");
        });
        intermediateFlightButton.setOnAction(event->{
            doCreateGame("IntermediateFlight");
        });

        Platform.runLater(this::start_view);        //metodo JavaFX che gestisce thread  (quando puoi esegui start_view())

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
            e.printStackTrace();         //todo: si possono migliorare grafiche catch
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


}
