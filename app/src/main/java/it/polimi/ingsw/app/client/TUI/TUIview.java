package it.polimi.ingsw.app.client.TUI;

import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.states.Login;
import it.polimi.ingsw.app.client.View;

public class TUIview extends View {
    private TUIState currentState = new Login();


    @Override
    public void start_view() {
        currentState.render();
    }

    public void display() {currentState.display();}

    @Override
    public void displayException(Exception e) {
        
    }
}
