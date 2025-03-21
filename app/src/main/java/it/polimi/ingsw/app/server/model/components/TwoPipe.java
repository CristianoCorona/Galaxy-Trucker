package it.polimi.ingsw.app.server.model.components;

public class TwoPipe extends Connector{
    public TwoPipe(String type){
        this.type = type;
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "TwoPipe" || otherConnector.type == "UniversalPipe")
            return true;
        else
            return false;
    }
}
