package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.CriterionType;
import it.polimi.ingsw.app.server.model.cards.Penalty;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;

public class LightCombatZone extends LightCard{
    private final List<LightCriterionType> criterion;
    private final List<LightPenalty> penalties;


    @JsonCreator
    public LightCombatZone(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("criterion") List<LightCriterionType> criterion,
            @JsonProperty("penalties") List<LightPenalty> penalties,
            @JsonProperty("image") String image
    ){
        super("CombatZone", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.criterion = criterion;
        this.penalties = penalties;
    }
}
