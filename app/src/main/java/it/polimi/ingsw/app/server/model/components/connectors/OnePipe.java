package it.polimi.ingsw.app.server.model.components.connectors;

import com.fasterxml.jackson.annotation.JsonCreator;

public class OnePipe extends Connector{
    @JsonCreator
    public OnePipe(){
        type = "OnePipe";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "OnePipe" || otherConnector.type == "UniversalPipe")
            return true;
        else
            return false;
    }
}
