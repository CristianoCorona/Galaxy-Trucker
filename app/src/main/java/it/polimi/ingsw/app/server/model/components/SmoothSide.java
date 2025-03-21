package it.polimi.ingsw.app.server.model.components;

public class SmoothSide extends Connector{
    public SmoothSide(String type){
        this.type = type;
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "SmoothSide")
            return true;
        else
            return false;
    }
}
