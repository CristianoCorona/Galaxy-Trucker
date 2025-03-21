package it.polimi.ingsw.app.server.model.components;

public class DoubleCannon extends Cannon{
    public DoubleCannon(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east, component_code);
    }

    @Override
    public void setCStrength() {
        // Assuming orientation aligned with direction of the cannon.
        if (this.orientation == Orientation.NORTH)
            strength = 2;
        else
            strength = 1;
    }
}
