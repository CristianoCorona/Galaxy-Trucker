package it.polimi.ingsw.app.server.exceptions;

public class AlreadyFinishedExc extends RuntimeException {
    public AlreadyFinishedExc() {
        super("You alredy have completed this phase! Wait for the other players to finish");
    }
}
