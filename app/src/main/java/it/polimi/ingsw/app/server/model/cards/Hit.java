package it.polimi.ingsw.app.server.model.cards;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.io.Serial;
import java.io.Serializable;

public class Hit implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Orientation orientation;
    private final HitType type;

    @JsonCreator
    public Hit(
            @JsonProperty("orientation") Orientation orientation, 
            @JsonProperty("type") HitType type
            ){
        this.orientation = orientation;
        this.type = type;
    }

    public Orientation getOrientation() {
        return orientation;
    }
    public HitType getType() {
        return type;
    }

    public boolean requiresChoice(Player player, Component target){
        return type.requiresChoice(player,target,orientation);
    }

}
