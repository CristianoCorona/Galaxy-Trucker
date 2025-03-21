package it.polimi.ingsw.app.server.model.components;

public class UniversalPipe extends Connector{
    public UniversalPipe(String type){
        this.type = type;
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "SmoothSide")
            return false;
        else
            return true;
    }
}
