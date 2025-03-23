package it.polimi.ingsw.app.server.model.components.connectors;

public class SmoothSide extends Connector{
    public SmoothSide(){
        type = "SmoothSide";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "SmoothSide")
            return true;
        else
            return false;
    }
}
