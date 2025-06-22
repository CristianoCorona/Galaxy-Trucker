package it.polimi.ingsw.app.client.LightModel.component;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LightCannon extends LightComponent{
    protected float strength;

    @JsonCreator
    public LightCannon(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Cann";
        strength = 1;
    }

    public void setPrimaryInfo(int info){ // To set strenght on rotation.
        strength = info;
    }

    public int getPrimaryInfo(){
        float aux = strength*10; // Do not remove aux!
        int out = (int) aux;
        return out;
    }

    @Override
    public String toString() {
        return component_code + '\n' +
                strength;
    }

}
