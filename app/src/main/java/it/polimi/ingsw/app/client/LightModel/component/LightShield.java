package it.polimi.ingsw.app.client.LightModel.component;

import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightShield extends LightComponent {
    public LightShield(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        super(north, west, south, east);
        component_code = "ShieldComponent";
    }

    @Override
    public String toString() {
        return   component_code + '\'' +
                 getOrientation() +'\n'+
                getLeft()
                ;
    }

    public Orientation getLeft() {
        return switch (this.getOrientation()) {
            case Orientation.NORTH -> Orientation.WEST;
            case Orientation.EAST -> Orientation.NORTH;
            case Orientation.SOUTH -> Orientation.EAST;
            case Orientation.WEST -> Orientation.SOUTH;
            default -> null;
        };
    }
}
