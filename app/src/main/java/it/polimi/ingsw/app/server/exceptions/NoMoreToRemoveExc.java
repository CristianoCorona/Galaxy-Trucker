package it.polimi.ingsw.app.server.exceptions;

public class NoMoreToRemoveExc extends Exception{
    public NoMoreToRemoveExc(){
        super("Not enough to remove");
    }
}
