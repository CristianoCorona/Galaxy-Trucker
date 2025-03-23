package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class DoubleCannon extends Cannon{
    public DoubleCannon(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        this.component_code = "DoubleCannon";
    }

    @Override
    public void setPrimaryInfo(int info) {
        // Assuming orientation aligned with direction of the cannon.
        if (Orientation.values()[info] == Orientation.NORTH)
            strength = 2;
        else
            strength = 1;
    }
}
