package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

public class LightAbandonedShip extends LightCard{
    private int count=0;
    private boolean anybodyLanded = false;
    private int currPlayerLostCrew=0;
    private Player currPlayer=null;

    public LightAbandonedShip(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
    ){
        super("AbandonedShip",game , context, level, lostDays, rewardCredits, lostThings, image);
    }
}
