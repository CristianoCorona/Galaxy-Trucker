package it.polimi.ingsw.app.server.exceptions;

public class HandEmptyExc extends RuntimeException {
    public HandEmptyExc() {
        super("You're not holding anything");
    }
}
