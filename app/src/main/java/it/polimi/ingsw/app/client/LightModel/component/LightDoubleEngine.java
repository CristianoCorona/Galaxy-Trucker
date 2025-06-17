package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LightDoubleEngine extends LightEngine{
    @JsonCreator
    public LightDoubleEngine(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn);
        component_code = "2ceng";
        strength = 2;
    }

}
