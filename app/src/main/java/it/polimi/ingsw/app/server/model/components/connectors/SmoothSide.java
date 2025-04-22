package it.polimi.ingsw.app.server.model.components.connectors;

import com.fasterxml.jackson.annotation.JsonCreator;

public class SmoothSide extends Connector{
    @JsonCreator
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
