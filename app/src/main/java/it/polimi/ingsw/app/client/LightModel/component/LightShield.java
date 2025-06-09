package it.polimi.ingsw.app.client.LightModel.component;

import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightShield extends LightComponent {
    public LightShield(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        super(north, west, south, east);
        component_code = "ShieldComponent";
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                "Protected:" + getOrientation() + getLeft()
                ;
    }

    public Orientation getLeft() {
        return switch (this.getOrientation()) {
            case NORTH -> Orientation.WEST;
            case EAST -> Orientation.NORTH;
            case SOUTH -> Orientation.EAST;
            case WEST -> Orientation.SOUTH;
        };
    }
}
