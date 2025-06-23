package it.polimi.ingsw.app.client.GUI.app;


import it.polimi.ingsw.app.networking.Client;

//serve per javaFx:Perché serve?
//JavaFX ti obbliga a lanciare l’app con Application.launch(), che invoca internamente un suo main(). Non puoi passare parametri a quel main, quindi mettiamo il client in un singleton che puoi poi leggere dentro GUIApp.
public class ClientHolder {
    private static Client client;

    public static void set(Client c){
        client = c;
    }

    public static Client get(){
        return client;
    }
}
