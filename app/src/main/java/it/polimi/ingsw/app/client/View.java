package it.polimi.ingsw.app.client;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.networking.Client;

public abstract class View {
    protected Client client;
    protected LightGame game;

    //TODO interfaccia comune GUI-TUI:
    public View(Client client) {
        this.client = client;
    }
    public View(Client client,LightGame game) {
        this.client = client;
        this.game = game;
    }
    public abstract void start_view();
    public void setGame(LightGame game){
        this.game = game;
    }
    //"routines di stampa"
    public abstract void display(); //in base allo stato, mostra ciò che è sensato mostrare
    public abstract void displayException(Exception e);
}
