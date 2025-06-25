package it.polimi.ingsw.app.client;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class View {
    protected Client client;
    protected ModelUpdater model;

    //TODO interfaccia comune GUI-TUI:
    public View(Client client) {
        this.client = client;
    }
    public View(Client client,ModelUpdater model) {
        this.client = client;
        this.model = model;
    }
    public abstract void start_view();
    public void setModelUpdater(ModelUpdater model){ this.model = model;}
    //"routines di stampa"
    public abstract void display(); //in base allo stato, mostra ciò che è sensato mostrare
    public abstract void displayException(Exception e);
    public abstract void waitState();
    public abstract View advance();
    public abstract void handleInput(String input);
    public Client getClient() { return client;}
    public abstract void handleException(Exception e);
    public abstract void handleDisplay();
}
