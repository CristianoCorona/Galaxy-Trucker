package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;

public class Penalty {
    private final Game game;
    private final int toLoose;
    private final HashMap<Player,Component> targets;
    private final PenaltyType penaltyType;

    public Penalty(Game game,int toLoose, HashMap<Player,Component> targets, PenaltyType penaltyType) {
        this.game = game;
        this.toLoose = toLoose;
        this.targets = targets;
        this.penaltyType = penaltyType;
    }

    public void apply(Game game,List<Player> players) {
        if(penaltyType == PenaltyType.HIT){penaltyType.apply(game,players,targets);}
        else penaltyType.apply(game,players,toLoose);
    }

    public PenaltyType getPenaltyType() {
        return penaltyType;
    }

    public int getToLoose() {
        return toLoose;
    }
}
