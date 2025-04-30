package it.polimi.ingsw.app.server.exceptions;

public class CannotFlipHourglassExc extends RuntimeException {
    public CannotFlipHourglassExc() {
        super("Cannot flip hourglass right now");
    }
}
