package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Optional;

public class LightSpecialCargo extends LightCargoHold{

    @JsonCreator
    public LightSpecialCargo(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn,
            @JsonProperty("maxCompartments") int maxCompartments
    ){
        super(componentID,conn,maxCompartments);
        this.component_code = "SpCa";

    }
}
