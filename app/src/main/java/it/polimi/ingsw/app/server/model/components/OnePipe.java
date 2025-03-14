package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExe;

public class OnePipe extends Connector{
    public OnePipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExe {
        if (otherConnector.type == "OnePipe" || otherConnector.type == "UniversalPipe")
            return;
        else
            throw new IllegalConnectionExe("Incompatible connectors"); 
    }
}
