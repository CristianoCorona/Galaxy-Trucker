package it.polimi.ingsw.app.client.LightModel.component;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LightLifeSupport extends LightComponent {
    private final LightType type;

    @JsonCreator
    public LightLifeSupport(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn,
            @JsonProperty("color") String color
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Life";
        if (color.equals("Orange"))
            type  = LightType.ORANGE_ALIEN;
        else
            type = LightType.PURPLE_ALIEN;
    }

    public LightType getType(){
        return type;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                type;
    }
}
