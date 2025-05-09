package it.polimi.ingsw.app.server.exceptions;

public class AlienLimitReachedExc extends RuntimeException {
    public AlienLimitReachedExc() {
        super("You already reached the limit for this type of alien");
    }
}
