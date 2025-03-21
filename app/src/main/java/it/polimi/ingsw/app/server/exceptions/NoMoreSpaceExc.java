package it.polimi.ingsw.app.server.exceptions;

public class NoMoreSpaceExc extends Exception{
    public NoMoreSpaceExc(){
        super("Exiding maximum Cabin capacity");
    }
}
