package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;


public class LightStardust extends LightCard {
    @JsonCreator
    public LightStardust(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
    ) {
        super("Stardust", game, context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void show() {
        super.show();
        CardTUI.drawCard(this);
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println("Type \"next\" to move forward: ");
        ResolvingCard.setReady();
    }

    @Override
    public void penalty(){
        super.penalty();
        LightPlayer player = game.getContext().getPlayersInvolved().getFirst();
        ShipTUI.drawShip(player.getShip()); //only one player involved
        FlightBoardTUI.draw(game.getFlightboard());
        int exposedConnectors = player.getValueFromCriterion(LightCriterionType.EXPOSED_CONNECTORS);
        if(exposedConnectors>0){
            System.out.println(TerminalHelper.ANSI_RED + "You have " + exposedConnectors + " exposed connectors. Prepare yourself to loose some flight days."+TerminalHelper.ANSI_RESET);
        }
        else{
            System.out.println(TerminalHelper.ANSI_GREEN + "Great news! You have no exposed connectors; this storm to you it's just cosmic glitter." + TerminalHelper.ANSI_RESET);
        }
        System.out.println("Type \"next\" to move forward: ");
        ResolvingCard.setReady();
    }

}
