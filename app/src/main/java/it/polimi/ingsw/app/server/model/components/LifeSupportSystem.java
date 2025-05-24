package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class LifeSupportSystem extends Component{
    private final Type type;

    public LifeSupportSystem(Connector north,Connector west,Connector south,Connector east,String color) {
        super(north,west,south,east);
        component_code = "LifeSupportSystem";
        if (color.equals("Orange"))
            type  = Type.ORANGE_ALIEN;
        else
            type = Type.PURPLE_ALIEN;
    }

    @JsonCreator
    public LifeSupportSystem(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn,
            @JsonProperty("color") String color
    ) {
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "LifeSupportSystem";
        if (color.equals("Orange"))
            type  = Type.ORANGE_ALIEN;
        else  
            type = Type.PURPLE_ALIEN;
    }

    @Override
    public Type getType(){
        return type;
    }

}
