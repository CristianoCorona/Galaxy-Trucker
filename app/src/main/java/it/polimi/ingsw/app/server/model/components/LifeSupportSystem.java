package it.polimi.ingsw.app.server.model.components;

import java.util.ArrayList;
import java.util.Map;

public class LifeSupportSystem extends Component{
    private final Type type;

    public LifeSupportSystem(Connector north, Connector west, Connector south, Connector east, String color){
        super(north, west, south, east);
        component_code = "LifeSupportSystem";
        if (color == "Orange")
            type  = Type.ORANGE_ALIEN;
        else  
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
