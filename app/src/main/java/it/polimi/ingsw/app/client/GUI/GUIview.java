package it.polimi.ingsw.app.client.GUI;

import it.polimi.ingsw.app.client.GUI.app.GUIApp;
import it.polimi.ingsw.app.client.View;
import javafx.application.Application;

public class GUIview extends View {
    @Override
    public void start_view(){
        Application.launch(GUIApp.class);
    }
}
