package it.polimi.ingsw.app.client.GUI.controllers;


import it.polimi.ingsw.app.client.GUI.models.LoginModel;

import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TextField;


public class LoginController extends PhaseController{

    @FXML private TextField nicknameField;
    @FXML private ChoiceBox<PlayerColor> colorChoice;
    @FXML private RadioButton   joinRb, createRb;
    @FXML private RadioButton firstFlightRb, intermediateFlightRb;
    @FXML private Button confirmBtn;

    private final LoginModel vm = new LoginModel();

    @FXML
    public void initialize() {
        //choiceBox and binding
        colorChoice.getItems().setAll(PlayerColor.values());
        nicknameField.textProperty().bindBidirectional(vm.nicknameProperty());
        colorChoice.valueProperty().bindBidirectional(vm.colorProperty());

        //join/create
        joinRb.selectedProperty().addListener((obs,old,v)->vm.createGameProperty().set(!v));
        createRb.selectedProperty().addListener((obs,old,v)->vm.createGameProperty().set(v));

        //first/intermediate flight
        vm.createGameProperty().addListener((obs,old,v)->{
            firstFlightRb.setDisable(!v);
            intermediateFlightRb.setDisable(!v);
        });

        firstFlightRb.selectedProperty().bind(vm.intermediateFlightProperty().not());
        intermediateFlightRb.selectedProperty().bind(vm.intermediateFlightProperty());


        joinRb.setSelected(true);
        firstFlightRb.setSelected(true);

        confirmBtn.disableProperty().bind(vm.nicknameProperty().isEmpty().or(vm.colorProperty().isNull()));
    }

    @FXML
    private void onConfirm() {
        PlayerColor col = vm.colorProperty().get();
        String nick     = vm.nicknameProperty().get();
        boolean create  = vm.createGameProperty().get();
        boolean inter   = vm.intermediateFlightProperty().get();



        try {
            if (create) {
                //createGame(inter,nick,col);   // TODO
            } else {
                //joinGame(inter,nick,col);        // TODO per qualche ragione i metodi sono usati ma non sono mai stati definiti da nessuna parte... (╯°□°)╯︵ ┻━┻ 
            }
            changePhase("/views/phases/Assembling.fxml");
        } catch (Exception e) {
            // Alert
            Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
            a.showAndWait();
        }
    }

    @Override
    protected void initializeBindings() {
        //NOT USED
    }
}
