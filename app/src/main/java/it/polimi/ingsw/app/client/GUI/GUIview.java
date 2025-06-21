package it.polimi.ingsw.app.client.GUI;

import it.polimi.ingsw.app.client.GUI.app.GUIApp;
import it.polimi.ingsw.app.networking.Client;

import it.polimi.ingsw.app.client.View;
import javafx.application.Application;

// Yoo Lory here! Ho aggiunto costruttore al volo da sistemare e metodi vuoti almeno compila :)
public class GUIview extends View {
    public GUIview(Client client){
        super(client);
    }
    @Override
    public void start_view(){
        Application.launch(GUIApp.class);
    }
    @Override
    public void handleInput(String input) {
        // TODO Auto-generated method stub
        
    }
    @Override
    public void displayException(Exception e) {
        // TODO Auto-generated method stub
        
    }
    @Override
    public void waitState() {
        // TODO Auto-generated method stub
        
    }
    @Override
    public void display() {
        // TODO Auto-generated method stub
        
    }
    @Override
    public View advance() {
        // TODO Auto-generated method stub
        return null;
    }
}
