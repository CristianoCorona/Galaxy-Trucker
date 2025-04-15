package it.polimi.ingsw.app.server.exceptions;

public class CannotAdvanceExc extends RuntimeException {
    public CannotAdvanceExc() {
        super("Cannot advance to the next phase. You still have stuff to do!");
    }
}
