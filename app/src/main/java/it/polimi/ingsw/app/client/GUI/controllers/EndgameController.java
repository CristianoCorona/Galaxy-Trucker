package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.fxml.Initializable;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class EndgameController extends GUIview implements Initializable {
    private PlayerColor color;
    private ModelUpdater model;
    private Stage stage;
    LightGame game;

    public EndgameController(Client client, ModelUpdater model, PlayerColor color, Stage stage) {
        super(client);
        this.client=client;
        this.model=model;
        this.color=color;
        this.stage=stage;
        this.game=model.getGame();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
