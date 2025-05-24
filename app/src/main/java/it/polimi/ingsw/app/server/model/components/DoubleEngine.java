package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class DoubleEngine extends Engine{
    public DoubleEngine (Connector north, Connector west, Connector south,Connector east){
        super(north, west, south, east);
        component_code = "DoubleEngine";
        strength = 2;
    }

    @JsonCreator
    public DoubleEngine(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn
    ){
        super(componentID,conn);
        component_code = "DoubleEngine";
        strength = 2;
    }
}
