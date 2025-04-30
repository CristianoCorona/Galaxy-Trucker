package it.polimi.ingsw.app.server.model.components.connectors;

import com.fasterxml.jackson.annotation.JsonCreator;

public class UniversalPipe extends Connector{
    @JsonCreator
    public UniversalPipe(){
        type = "UniversalPipe";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "SmoothSide")
            return false;
        else
            return true;
    }
}
