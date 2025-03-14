package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExe;

public class TwoPipe extends Connector{
    public TwoPipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExe {
        if (otherConnector.type == "TwoPipe" || otherConnector.type == "UniversalPipe")
            return;
        else
            throw new IllegalConnectionExe("Incompatible connectors");
    }
}
