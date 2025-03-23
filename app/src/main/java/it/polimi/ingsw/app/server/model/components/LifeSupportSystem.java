package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;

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
    public Type getType(){
        return type;
    }

}
