package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LightEngine extends LightComponent{
    protected int strength;

    @JsonCreator
    public LightEngine(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Eng";
        strength = 1;
    }

    public int getPrimaryInfo(){
        return strength;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                strength;
    }
}
