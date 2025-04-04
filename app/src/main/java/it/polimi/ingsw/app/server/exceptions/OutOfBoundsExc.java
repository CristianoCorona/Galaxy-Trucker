package it.polimi.ingsw.app.server.exceptions;

public class OutOfBoundsExc extends RuntimeException{
    public OutOfBoundsExc(){
        super("No components here, out of bounds");
    }
}
