package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.cards.PenaltyType;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.HashMap;
import java.util.Queue;

public class LightPenalty {
    private final int toLoose;
    private final HashMap<PlayerColor, LightComponent> targets;
    private final LightPenaltyType penaltyType;
    private final Queue<LightHit> hit;

    @JsonCreator
    public LightPenalty(
            @JsonProperty("toLoose") int toLoose,
            @JsonProperty("targets") HashMap<PlayerColor, LightComponent> targets,
            @JsonProperty("penaltyType") LightPenaltyType penaltyType,
            @JsonProperty("hit") Queue<LightHit> hit
    ){
        this.toLoose = toLoose;
        this.targets = targets;
        this.penaltyType = penaltyType;
        this.hit=hit;
    }
}
