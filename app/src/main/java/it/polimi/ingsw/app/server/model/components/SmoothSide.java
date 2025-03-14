package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExe;

public class SmoothSide extends Connector{
    public SmoothSide(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExe {
        if (otherConnector.type == "SmoothSide")
            return;
        else
            throw new IllegalConnectionExe("Incompatible connectors");
    }
}
