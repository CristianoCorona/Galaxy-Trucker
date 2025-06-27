package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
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

import java.io.IOException;
import java.util.List;


public class LightSlavers extends LightCard {
    private final int strength;
    private boolean isFirstChoice=true;
    private int prevCrew;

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

    @Override
    public void displayYesOrNoChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        System.out.println(TerminalHelper.ANSI_GREEN + "You beat the evil pirates!" + TerminalHelper.ANSI_RESET);
        System.out.println("Your cannon power is " + target.getValueFromCriterion(LightCriterionType.CANNON_POWER)/10 +", whereas Slavers have strength = " + strength);
        System.out.println("Would you like to earn the reward? You'll earn "+rewardCredits+" credits, but you'll lose " + lostDays+" days");
        System.out.println(("* y/n"));
    }

    @Override
    public void handleYesOrNoChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].equalsIgnoreCase("Y") && parts.length == 1) {
            try {
                view.getClient().handleChoice(view.getClient().getMyColor(), true, 0, 0, 0 , 0, 0);
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        }
        else if(parts[0].equalsIgnoreCase("N") && parts.length == 1){
            try {
                view.getClient().handleChoice(view.getClient().getMyColor(), false, 0, 0, 0 , 0, 0);
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void displayCrewChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        int currCrew = target.getValueFromCriterion(LightCriterionType.CREW_NUMBER);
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
        System.out.println("You need to sacrifice (if you can) "+ (lostThings - (prevCrew - currCrew)) +" crewmates.");
        prevCrew = currCrew;
        System.out.println("* Type \"R row col num\" to kick #num crewmates out of cabin (row,col)");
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
                view.getClient().handleCrewChoice(view.getClient().getMyColor(),row_cab,col_cab,numCrew);
            } catch (IOException e){
                view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void displayBatteryChoice() {
        ResolvingCard.setReady();
        ShipTUI.drawShip(game.getPlayerFromColor(view.getClient().getMyColor()).getShip()); //Draw yous ship, eventually we could print a list or something better
        System.out.println(TerminalHelper.ANSI_YELLOW + "Your current power: " + game.getPlayerFromColor(view.getClient().getMyColor()).getValueFromCriterion(game.getContext().getCurrentCriterion())/10 + TerminalHelper.ANSI_RESET);
        System.out.println(TerminalHelper.ANSI_MAGENTA + "You could improve your Cannon Power by using batteries. Remember that the number to beat is " + strength + TerminalHelper.ANSI_RESET);
        System.out.println("  I r_bat col_bat r_doubleBat c_doubleBat       -> improve");
        System.out.println("               next                             -> I'm satisfied");

    }

    @Override
    public void handleBatteryChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("I") && parts.length == 5) {
            int row_bat = Integer.parseInt(parts[1]);
            int col_bat = Integer.parseInt(parts[2]);
            int row_doubleEng = Integer.parseInt(parts[3]);
            int col_doubleEng = Integer.parseInt(parts[4]);
            try {
                view.getClient().improveCriterion(view.getClient().getMyColor(), row_bat, col_bat, row_doubleEng, col_doubleEng); //TODO logic to force effect (maybe?). We surely need to handle the callback notification
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void show() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        FlightBoardTUI.draw(game.getFlightboard());
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED + "Slavers incoming! Type \"next\" to find out whether you are strong enough to survive: " + TerminalHelper.ANSI_RESET);
        ResolvingCard.setReady();
    }

    @Override
    public void setUp() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        //Display the result of the strength comparison
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_CYAN + "*Outcome of the battle: " +  TerminalHelper.ANSI_RESET);
        int playerPower = target.getValueFromCriterion(LightCriterionType.CANNON_POWER)/10;
        System.out.println("Your cannon power is " + playerPower +", whereas Pirates have strength = " + strength);
        System.out.print("This means you tied");
        System.out.println("Type \"next\" to see the other players' destiny: ");
        ResolvingCard.setReady();
    }

    @Override
    public void reward() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println("You lost some days!");
        System.out.println("Your current credits are now " + target.getCredits());
        System.out.println("Type \"next\" to move forward: ");
        ResolvingCard.setReady();
    }
}
