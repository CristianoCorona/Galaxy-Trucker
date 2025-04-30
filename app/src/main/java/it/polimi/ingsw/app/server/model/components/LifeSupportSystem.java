package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class LifeSupportSystem extends Component{
    private final Type type;

    @JsonCreator
    public LifeSupportSystem(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east, 
            @JsonProperty("color") String color
            ){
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
