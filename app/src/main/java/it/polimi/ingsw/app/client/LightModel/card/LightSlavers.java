package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;


public class LightSlavers extends LightCard {
    private final int strength;

    @JsonCreator
    public LightSlavers(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("strength") int strength,
            @JsonProperty("image") String image
    ){
        super("Slavers", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.strength = strength;
    }
}
