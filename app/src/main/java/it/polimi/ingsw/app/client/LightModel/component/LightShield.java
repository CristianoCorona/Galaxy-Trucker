package it.polimi.ingsw.app.client.LightModel.component;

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

    public LightOrientation getLeft() {
        return switch (this.getOrientation()) {
            case NORTH -> LightOrientation.WEST;
            case EAST -> LightOrientation.NORTH;
            case SOUTH -> LightOrientation.EAST;
            case WEST -> LightOrientation.SOUTH;
        };
    }
}
