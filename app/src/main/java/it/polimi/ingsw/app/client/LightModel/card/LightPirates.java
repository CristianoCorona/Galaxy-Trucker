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
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import net.bytebuddy.asm.Advice;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LightPirates extends LightCard{
    private final List<LightHit> hitPenalties;
    private final int strength;
    private boolean inAttack;


    @JsonCreator
    public LightPirates(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("hitPenalties") List<LightHit> hitPenalties,
            @JsonProperty("strength") int strength,
            @JsonProperty("image") String image
    ){
        super("Pirates", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.hitPenalties = hitPenalties;
        this.strength = strength;
        inAttack = false;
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
    public void displayYesOrNoChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        System.out.println(TerminalHelper.ANSI_GREEN + "You beat the evil pirates!" + TerminalHelper.ANSI_RESET);
        System.out.println("Your cannon power is " + target.getValueFromCriterion(LightCriterionType.CANNON_POWER)/10 +", whereas Pirates have strength = " + strength);
        System.out.println("Would you like to earn the reward? You'll earn "+rewardCredits+" credits, but you'll lose " + lostDays+" days");
        System.out.println(("* y/n"));
    }

    @Override
    public void handleYesOrNoChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("Y") && parts.length == 1) {
            try {
                view.getClient().handleChoice(view.getClient().getMyColor(), true, 0, 0, 0 , 0, 0);
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        }
        else if(parts[0].toUpperCase().equals("N") && parts.length == 1){
            try {
                view.getClient().useBatteryForHit(view.getClient().getMyColor(), false, 0, 0);//TODO logic to force effect (maybe?). We surely need to handle the callback notification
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
        System.out.println(TerminalHelper.ANSI_YELLOW + "Hit: ");
        System.out.println(context.getIncomingHit());
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED+"Target:"+TerminalHelper.ANSI_RESET);
        LightComponent c = context.getHitComponents().get(target.getRocket().getColor());
        ComponentTUI.drawComponent(c);
        System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "("+c.getRow()+","+c.getCol()+")\n");
        List<LightComponent> batteries = target.getShip().getComponents_map().get("Batt");
        System.out.println("Battery components:");
        int count = 0;
        for (LightComponent bat: batteries){
            System.out.println((count++)+") ");
            ComponentTUI.drawComponent(bat);
            System.out.println();
            System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "("+bat.getRow()+","+bat.getCol()+")\n");
        }
        System.out.println(TerminalHelper.ANSI_MAGENTA + "Your fate is in your hand; would you like to spend a battery and save the target component?"+TerminalHelper.ANSI_RESET);
        System.out.println("* Yes -> type \"Y row col\" to take one battery from (row,col)");
        System.out.println("*  No ->  type \"N\" ");
    }

    @Override
    public void handleCrewChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("Y") && parts.length == 3) {
            int row = Integer.parseInt(parts[1]);
            int col = Integer.parseInt(parts[2]);
            try {
                view.getClient().useBatteryForHit(view.getClient().getMyColor(), true, row, col);
            } catch (IOException e) {
                view.getClient().displayException(e);
            }
        }
        else if(parts[0].toUpperCase().equals("N") && parts.length == 1){
            try {
                view.getClient().useBatteryForHit(view.getClient().getMyColor(), false, 0, 0);//TODO logic to force effect (maybe?). We surely need to handle the callback notification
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
        System.out.println(TerminalHelper.ANSI_RED + "Pirates incoming! Type \"next\" to find out whether you are strong enough to survive: " + TerminalHelper.ANSI_RESET);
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
        System.out.print("This means you ");
        if(strength-playerPower > 0){
            System.out.println(TerminalHelper.ANSI_RED + "lost..." + TerminalHelper.ANSI_RESET);
        } else {
            System.out.println("tied.");
        }
        System.out.println("Type \"next\" to see the other players' destiny: ");
        ResolvingCard.setReady();
    }

    @Override
    public void attack() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        System.out.println(TerminalHelper.ANSI_RED + "You lost...time to survive the cannonades" + TerminalHelper.ANSI_RESET);
        inAttack = true;
        if(target.equals(game.getContext().getPlayersInvolved().getFirst())){//if I'm the first who lost
            System.out.println("Type \"next\" to see the hits results: ");
            ResolvingCard.setReady();
        } else {
            System.out.println("Wait for the first player who lost to move forward.");
        }
    }

    @Override
    public void penalty() {
        super.penalty();
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        System.out.println(TerminalHelper.ANSI_YELLOW + "Hit: ");
        System.out.println(context.getIncomingHit() + TerminalHelper.ANSI_RESET);
        System.out.println("Alright loosers, here's the situation:");
        List<LightPlayer> safe = game.getActive_players().stream().filter(LightPlayer::getShipSafe).toList();
        if(!safe.isEmpty()) {
            System.out.println(TerminalHelper.ANSI_GREEN + "SAFE PLAYERS:" + TerminalHelper.ANSI_RESET);
            for (LightPlayer p : safe) {
                System.out.println(TerminalHelper.ANSI_MAGENTA + "* " + p.getNickname() + TerminalHelper.ANSI_RESET + " (" + p.getRocket().getColor() + ")");
                ShipTUI.drawShip(p.getShip());
                if (context.getHitComponents().containsKey(p.getRocket().getColor())) {
                    System.out.println(TerminalHelper.ANSI_GREEN + "This component would be the target, but the ship is built very well and no damage is registered!" + TerminalHelper.ANSI_RESET);
                    LightComponent c = context.getHitComponents().get(p.getRocket().getColor());
                    ComponentTUI.drawComponent(c);
                    System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + " (" + c.getRow() + "," + c.getCol() + ")\n");
                } else {
                    System.out.println(TerminalHelper.ANSI_GREEN + "Fiuuuu! It was a close one, but " + p.getNickname() + " (" + p.getRocket().getColor() + ")" + " dodged the meteor!" + TerminalHelper.ANSI_RESET);
                }
            }
        }
        List<LightPlayer> penalized = game.getActive_players().stream().filter(p->!p.getShipSafe()).toList();
        if(!penalized.isEmpty()) {
            System.out.println(TerminalHelper.ANSI_RED + "Oh no...:" + TerminalHelper.ANSI_RESET);
            for (LightPlayer p : penalized) {
                System.out.println(TerminalHelper.ANSI_MAGENTA + "* " + p.getNickname() + TerminalHelper.ANSI_RESET + " (" + p.getRocket().getColor() + ")");
                ShipTUI.drawShip(p.getShip());
                System.out.println(TerminalHelper.ANSI_RED + "This component won't survive the cannonade." + TerminalHelper.ANSI_RESET);
                LightComponent c = context.getHitComponents().get(p.getRocket().getColor());
                ComponentTUI.drawComponent(c);
                System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "(" + c.getRow() + "," + c.getCol() + ")\n");
            }
        }
        if(target.getPosition()==1){
            System.out.println("Type \"next\" to advance:");
            ResolvingCard.setReady();
        }
        else{
            System.out.println("Wait for the leader to advance.");
        }
    }
}
