package it.polimi.ingsw.app.server.model.components;

public abstract class Connector{
    protected String type;
    public abstract boolean checkConnector(Connector otherConnector);
}
