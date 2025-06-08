package it.polimi.ingsw.app.client;

import it.polimi.ingsw.app.networking.Client;

public abstract class View {
    protected Client myClient;

    //TODO interfaccia comune GUI-TUI:
    public abstract void start_view();
    //"routines di stampa"
    public abstract void display(); //in base allo stato, mostra ciò che è sensato mostrare
    public abstract void displayException(Exception e);
}
