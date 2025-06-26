package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.server.model.cards.Context;

public class LightSabotage extends LightCard{

    int counter=3;

    @JsonCreator
    public LightSabotage(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
    ){
        super("Sabotage", game, context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void show() {
        super.show();
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED + "You have been target by the evil saboteurs!" + TerminalHelper.ANSI_RESET);
        System.out.println("Type \"next\" to find out if the yare going to hit you. They have " + counter-- + " devastating hit left:");
        ResolvingCard.setReady();
    }
}
