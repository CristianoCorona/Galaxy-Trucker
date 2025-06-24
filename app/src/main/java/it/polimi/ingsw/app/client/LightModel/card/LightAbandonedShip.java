package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.ComponentTUI;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.io.IOException;
import java.util.List;

public class LightAbandonedShip extends LightCard{
    private boolean isFirstChoice=true;
    private int currCrew;
    private int prevCrew;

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

    @Override
    public void displayCrewChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        currCrew = target.getValueFromCriterion(LightCriterionType.CREW_NUMBER);
        if(isFirstChoice){
            isFirstChoice=false;
            prevCrew = currCrew;
        }
        System.out.println("Your cabins are: ");
        List<LightComponent> cabs = target.getShip().getComponents_map().get("Cab");
        int count = 1;
        for (LightComponent c: cabs){
            System.out.println((count++)+") ");
            ComponentTUI.drawComponent(c);
            System.out.println();
            System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "("+c.getRow()+","+c.getCol()+")\n");
        }
        System.out.println("Would you like to explore the abandoned ship? You need to loose "+ (lostThings - (prevCrew - currCrew)) +" crewmates.");
        prevCrew = currCrew; //TODO fix
        System.out.println("Keep in mind you will also loose "+ lostDays + " day"+(lostDays>1?"s":""));
        System.out.println("* Yes -> type \"R row col num\" to kick #num crewmates out of cabin (row,col)");
        System.out.println("*  No ->  type \"next\" ");
        ResolvingCard.setReady();
    }

    @Override
    public void handleCrewChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("R") && parts.length == 4) {
            int row_cab = Integer.parseInt(parts[1]);
            int col_cab = Integer.parseInt(parts[2]);
            int numCrew = Integer.parseInt(parts[3]);
            try{
                view.getClient().handleCrewChoice(view.getClient().getMyColor(),row_cab,col_cab,numCrew); //TODO logic to force effect (maybe?). We surely need to handle the callback notification
            } catch (IOException e){
                view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }


    @Override
    public void setUp() { //if the player cannot land
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED + "You don't have enough crewmates to explore the ship"+ TerminalHelper.ANSI_RESET);
        System.out.println("Type \"next\" to continue:");
        ResolvingCard.setReady();
    }

    @Override
    public void reward() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println(TerminalHelper.ANSI_GREEN + "You have now " + target.getCredits() + " credits" + TerminalHelper.ANSI_RESET);
        System.out.println("Type \"next\" to continue:");
        ResolvingCard.setReady();
    }
}

