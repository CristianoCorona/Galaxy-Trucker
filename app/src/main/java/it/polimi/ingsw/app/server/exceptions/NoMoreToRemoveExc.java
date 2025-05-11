package it.polimi.ingsw.app.server.exceptions;

public class NoMoreToRemoveExc extends RuntimeException{
    public NoMoreToRemoveExc(){
        super("Not enough to remove");
    }
}
