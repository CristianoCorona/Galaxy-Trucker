package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LightPirates extends LightCard{
    private final List<LightHit> hitPenalties;
    private final int strength;


    @JsonCreator
    public LightPirates(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("hitPenalties") List<LightHit> hitPenalties,
            @JsonProperty("strength") int strength,
            @JsonProperty("image") String image
    ){
        super("Pirates", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.hitPenalties = hitPenalties;
        this.strength = strength;
    }
}
