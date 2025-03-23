package it.polimi.ingsw.app.server.model.components.connectors;

public class UniversalPipe extends Connector{
    public UniversalPipe(){
        type = "UniversalPipe";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "SmoothSide")
            return false;
        else
            return true;
    }
}
