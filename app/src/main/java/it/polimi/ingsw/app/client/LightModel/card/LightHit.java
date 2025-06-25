package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.cards.HitType;
import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightHit {
    private final Orientation orientation;
    private final HitType hit;

    @JsonCreator
    public LightHit(
            @JsonProperty("orientation") Orientation orientation,
            @JsonProperty("type") HitType type
    ){
        this.orientation = orientation;
        this.hit = type;
    }

    public LightHit(Hit incomingHit) {
        if (incomingHit == null){
            orientation = null;
            hit = null;
            return;
        }
        orientation = incomingHit.getOrientation();
        hit = incomingHit.getType();
    }

    @Override
    public String toString() {
        String direction;
        switch(orientation){
            case NORTH -> direction = "↓";
            case WEST ->  direction = "→";
            case SOUTH -> direction = "↑";
            case EAST -> direction = "←";
            default -> direction = "null(serialization problem)";
        }
        return "* Type: " + hit.getName() + '\n' +
                "* Orientation: " + direction + '\n';
    }
}
