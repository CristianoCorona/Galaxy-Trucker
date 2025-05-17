package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class DoubleCannon extends Cannon{

    public DoubleCannon(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        this.component_code = "DoubleCannon";
        strength = 2;
    }

    @JsonCreator
    public DoubleCannon(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "DoubleCannon";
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
