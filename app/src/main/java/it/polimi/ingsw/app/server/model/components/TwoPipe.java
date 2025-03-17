package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExc;

public class TwoPipe extends Connector{
    public TwoPipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExc {
        if (otherConnector.type == "TwoPipe" || otherConnector.type == "UniversalPipe")
            return;
        else
            throw new IllegalConnectionExc("Incompatible connectors");
    }
}
