package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExc;

public class OnePipe extends Connector{
    public OnePipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExc {
        if (otherConnector.type == "OnePipe" || otherConnector.type == "UniversalPipe")
            return;
        else
            throw new IllegalConnectionExc("Incompatible connectors"); 
    }
}
