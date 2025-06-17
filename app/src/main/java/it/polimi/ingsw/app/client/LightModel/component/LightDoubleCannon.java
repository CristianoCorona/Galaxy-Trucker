package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightDoubleCannon extends LightCannon{

    @JsonCreator
    public LightDoubleCannon(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn);
        component_code = "2cann";
        strength = 2;
    }


    public void setPrimaryInfo(int info) {
        // Assuming orientation aligned with direction of the cannon.
        if (Orientation.values()[info] == Orientation.NORTH)
            strength = 2;
        else
            strength = 1;
    }

}
