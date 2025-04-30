package it.polimi.ingsw.app.server.exceptions;

public class HandFullExc extends RuntimeException {
    public HandFullExc() {
        super("You're already holding something");
    }
}
