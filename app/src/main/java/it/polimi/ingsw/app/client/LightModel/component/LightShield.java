package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightShield extends LightComponent {

    @JsonCreator
    public LightShield(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Shield";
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
