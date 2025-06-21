package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Optional;

public class LightStructuralModule extends LightComponent{
    @JsonCreator
    public LightStructuralModule(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        this.component_code = "Stru";
    }

    @Override
    public String toString() {
        return component_code;
    }
}
