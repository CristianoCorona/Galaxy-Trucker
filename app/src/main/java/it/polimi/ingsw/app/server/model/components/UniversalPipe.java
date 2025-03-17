package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExc;

public class UniversalPipe extends Connector{
    public UniversalPipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExc {
        if (otherConnector.type == "SmoothSide")
            throw new IllegalConnectionExc("Incompatible connectors"); 
        else
            return;
    }
}
