package it.polimi.ingsw.app.server.exceptions;

public class EmptyExc extends RuntimeException {
    public EmptyExc() {
        super("You are trying to get something out of an empty space");
    }
}
