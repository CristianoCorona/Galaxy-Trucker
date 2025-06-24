package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;
import java.util.Queue;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Penalty {
    private final Game game;
    private final int toLoose;
    private final HashMap<PlayerColor,Component> targets;
    private final PenaltyType penaltyType;
    private final Queue<Hit> hit;

    @JsonCreator
    public Penalty(
            @JacksonInject Game game,
            @JsonProperty("toLoose") int toLoose,
            @JsonProperty("targets") HashMap<PlayerColor,Component> targets,
            @JsonProperty("penaltyType") PenaltyType penaltyType,
            @JsonProperty("hit") Queue<Hit> hit
            ){
        this.game = game;
        this.toLoose = toLoose;
        this.targets = targets;
        this.penaltyType = penaltyType;
        this.hit=hit;
    }

    public void apply(List<Player> players) {
        if(penaltyType == PenaltyType.HIT){penaltyType.apply(game,players,targets);}
        else penaltyType.apply(game,players,toLoose);
    }

    public void addTarget(Player player, Component target){
        targets.put(player.getRocket().getColor(),target);
    }

    public PenaltyType getPenaltyType() {
        return penaltyType;
    }

    public int getToLoose() {
        return toLoose;
    }

    public Hit getHit() {
        return hit.poll();
    }
}
