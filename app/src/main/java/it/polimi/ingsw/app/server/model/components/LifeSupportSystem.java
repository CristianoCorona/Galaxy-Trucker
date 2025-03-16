package it.polimi.ingsw.app.server.model.components;

import java.util.ArrayList;
import java.util.Map;

import it.polimi.ingsw.app.server.exceptions.MethodNotFoundExe;

public class LifeSupportSystem extends Component{
    private Type type;

    public LifeSupportSystem(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code, String color){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
        if (color == "orange")
            type  = Type.ORANGE_ALIEN;
        else if (color == "Purple")
            type = Type.PURPLE_ALIEN;
    }

    @Override
    public void insertCorrectShipDB(Map<String, ArrayList<Component>> components_map) {
        return;
    }
    @Override
    public void removeCorrectShipDB(Map<String, ArrayList<Component>> components_map) {
        return;
    }

    @Override
    public Type getType(){
        return type;
    }

}
