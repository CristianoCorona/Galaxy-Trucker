package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.IllegalConnectionExe;

public class UniversalPipe extends Connector{
    public UniversalPipe(String type){
        this.type = type;
    }

    @Override
    public void checkConnector(Connector otherConnector) throws IllegalConnectionExe {
        // TODO Auto-generated method stub

    }
}
