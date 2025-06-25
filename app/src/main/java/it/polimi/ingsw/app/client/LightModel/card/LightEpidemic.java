package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.ComponentTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.List;

public class LightEpidemic extends LightCard {

    @JsonCreator
    public LightEpidemic(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
    ){
        super("Epidemic", game, context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void displayCrewChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED+"You got hit by epidemic"+TerminalHelper.ANSI_RESET);
        System.out.println("Select one cabin that has another one adjacent to it to sacrifice one crew mate and save the others:");
        System.out.println("-> Type \"r c\" to choose cabin in position (r,c)");
        ResolvingCard.setReady();
    }

    @Override
    public void handleCrewChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2) {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
        try{
            int row =  Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            try{
                view.getClient().handleCrewChoice(view.getClient().getMyColor(),row,col,1);
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        } catch(NumberFormatException e){
            System.out.println(TerminalHelper.ANSI_RED + "Please type two integer numbers" + TerminalHelper.ANSI_RESET);
        }
    }
}
