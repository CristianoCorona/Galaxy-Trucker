package it.polimi.ingsw.app.server.model.components;
import java.util.ArrayList;
import java.util.Map;

public class StructuralModule extends Component{
    public StructuralModule(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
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
