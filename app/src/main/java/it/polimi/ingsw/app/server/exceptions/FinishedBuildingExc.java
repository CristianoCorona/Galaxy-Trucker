package it.polimi.ingsw.app.server.exceptions;

public class FinishedBuildingExc extends RuntimeException {
    public FinishedBuildingExc() {
        super("You alredy have placed your rocket! Wait for the other players to finish");
    }
}
