package it.polimi.ingsw.app.server.model.components;
import java.util.ArrayList;
import java.util.Map;

public class StructuralModule extends Component{
    public StructuralModule(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        super(orientation, north, west, south, east);
    }

    @Override
    public void insertCorrectShipDB(Map<String, ArrayList<Component>> components_map) {
        return;
    }

    @Override
    public void removeCorrectShipDB(Map<String, ArrayList<Component>> components_map) {
        return;
    }
}
