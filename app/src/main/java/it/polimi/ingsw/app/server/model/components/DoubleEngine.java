package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class DoubleEngine extends Engine{
    @JsonCreator
    public DoubleEngine(
           @JsonProperty("connection[0]") Connector north, 
            Connector west, 
            Connector south, 
            Connector east
            ){
        super(north, west, south, east);
        this.component_code = "DoubleEngine";
        strength = 2; // already setted
    }
}
