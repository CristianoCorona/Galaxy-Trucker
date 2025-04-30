package it.polimi.ingsw.app.server.exceptions;

public class DeckAlreadyTakenExc extends RuntimeException {
    public DeckAlreadyTakenExc() {
        super("The deck you are trying to take has already been taken by somebody else!");
    }
}
