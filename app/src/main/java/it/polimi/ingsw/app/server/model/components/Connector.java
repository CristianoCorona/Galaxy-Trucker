package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExe;

public abstract class Connector{
    protected String type;

    public abstract void checkConnector(Connector otherConnector) throws IllegalConnectionExe;
}
