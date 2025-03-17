package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExc;

public class SmoothSide extends Connector{
    public SmoothSide(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExc {
        if (otherConnector.type == "SmoothSide")
            return;
        else
            throw new IllegalConnectionExc("Incompatible connectors");
    }
}
