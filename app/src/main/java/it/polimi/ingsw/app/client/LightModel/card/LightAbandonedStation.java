package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.List;

public class LightAbandonedStation extends  LightCard {
    //note that crewRequired is just another day for lostThings; it's always an int, but there's no loss in this card
    private final List<LightGoodsType> goods;
    private int count = 0;
    private boolean anybodyLanded = false;
    private Player currPlayer=null;

    @JsonCreator
    public LightAbandonedStation(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int crewRequired,
            @JsonProperty("goods") List <LightGoodsType> goods,
            @JsonProperty("image") String image
    ){
        super("AbandonedStation", game, context, level, lostDays, rewardCredits, crewRequired, image);
        this.goods = goods;
    }
}
