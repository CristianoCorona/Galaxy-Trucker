package it.polimi.ingsw.app.server.model.cards;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

public class Hit {
    private Orientation orientation;
    private HitType type;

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
