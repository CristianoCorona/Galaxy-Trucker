package it.polimi.ingsw.app.server.exceptions;

public class InvalidSpaceExc extends RuntimeException {
    public InvalidSpaceExc() {
        super("You tried to get something out of the grid");
    }
    public InvalidSpaceExc(String mess) { super(mess);}
}
