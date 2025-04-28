package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Penalty {
    private final Game game;
    private final int toLoose;
    private final HashMap<Player,Component> targets;
    private final PenaltyType penaltyType;

    @JsonCreator
    public Penalty(
            @JacksonInject Game game,
            @JsonProperty("toLoose") int toLoose, 
            @JsonProperty("targets") HashMap<Player,Component> targets, 
            @JsonProperty("penaltyType") PenaltyType penaltyType
            ){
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
