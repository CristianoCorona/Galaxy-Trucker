package it.polimi.ingsw.app.GUI.controllers;

import it.polimi.ingsw.app.CLI_CLIENT.game.Game;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public abstract class PhaseController {
    protected Game game;
    protected Stage stage;

    public void init(Game game, Stage stage){
        this.game = game;
        this.stage = stage;
        initializeBindings();
    }

    protected abstract void initializeBindings();

    protected void changePhase(String phaseFxml){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/phases/"+phaseFxml));
            Parent root = loader.load();

            PhaseController controller = loader.getController();
            controller.init(game, stage);

            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
