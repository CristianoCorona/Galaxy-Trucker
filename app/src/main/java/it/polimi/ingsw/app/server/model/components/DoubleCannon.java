package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class DoubleCannon extends Cannon{
    @JsonCreator
    public DoubleCannon(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east
            ){
        super(north, west, south, east);
        this.component_code = "DoubleCannon";
        strength = 2;
    }

    @Override
    public void setPrimaryInfo(int info) {
        // Assuming orientation aligned with direction of the cannon.
        if (Orientation.values()[info] == Orientation.NORTH)
            strength = 2;
        else
            strength = 1;
    }

    @Override
    public void rightRotate() {
        super.rightRotate();
        this.setPrimaryInfo(this.orientation.ordinal());
    }

    @Override
    public void leftRotate() {
        super.leftRotate();
        this.setPrimaryInfo(this.orientation.ordinal());
    }
}
