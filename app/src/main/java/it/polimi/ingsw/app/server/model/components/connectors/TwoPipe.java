package it.polimi.ingsw.app.server.model.components.connectors;

public class TwoPipe extends Connector{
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
