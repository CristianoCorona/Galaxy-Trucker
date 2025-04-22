package it.polimi.ingsw.app.server.model.components.connectors;

import com.fasterxml.jackson.annotation.JsonCreator;

public class TwoPipe extends Connector{
    @JsonCreator
    public TwoPipe(){
        type = "TwoPipe";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "TwoPipe" || otherConnector.type == "UniversalPipe")
            return true;
        else
            return false;
    }
}
