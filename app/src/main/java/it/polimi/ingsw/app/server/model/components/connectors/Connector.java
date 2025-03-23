package it.polimi.ingsw.app.server.model.components.connectors;

public abstract class Connector{
    protected String type;
    public abstract boolean checkConnector(Connector otherConnector);
    
    public String getType(){
        return type;
    }
}
