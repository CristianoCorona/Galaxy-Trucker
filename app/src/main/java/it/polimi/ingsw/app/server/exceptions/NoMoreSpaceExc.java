package it.polimi.ingsw.app.server.exceptions;

public class NoMoreSpaceExc extends RuntimeException{
    public NoMoreSpaceExc(){
        super("Exceeding maximum capacity");
    }
}
