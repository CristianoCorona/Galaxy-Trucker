package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import javafx.scene.effect.Light;

import java.util.HashMap;
import java.util.List;

public class LightMeteorSwarm extends LightCard{
    private final List<LightHit> incomingMeteors;

    @JsonCreator
    public LightMeteorSwarm(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("incomingMeteors") List<LightHit> incomingMeteors,
            @JsonProperty("image") String image
    ){
        super("MeteorSwarm", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.incomingMeteors = incomingMeteors;
    }
}
