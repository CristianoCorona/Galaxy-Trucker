package it.polimi.ingsw.app.server.exceptions;

public class GameAlreadyStartedExc extends RuntimeException{
    public GameAlreadyStartedExc(){
        super("A game is still in progress");
    }
    
}
