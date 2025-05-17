package it.polimi.ingsw.app.server.exceptions;

public class InvalidStateExc extends RuntimeException {
    public InvalidStateExc() {
        super("You can't perform this action during this phase of the game!");
    }
    public InvalidStateExc(String message) {
        super(message);
    }
}
