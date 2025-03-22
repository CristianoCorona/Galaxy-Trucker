package it.polimi.ingsw.app.server.model.components;

public class OnePipe extends Connector{
    public OnePipe(){
        type = "OnePipe";
    }

    @Override
    public boolean checkConnector(Connector otherConnector) {
        if (otherConnector.type == "OnePipe" || otherConnector.type == "UniversalPipe")
            return true;
        else
            return false;
    }
}
