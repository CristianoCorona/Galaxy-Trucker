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
import it.polimi.ingsw.app.server.model.cards.Hit;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import javafx.scene.effect.Light;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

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

    @Override
    public void displayBatteryChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        System.out.println(TerminalHelper.ANSI_YELLOW + "Meteor: ");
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
        ResolvingCard.setReady();
    }

    @Override
    public void handleBatteryChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("Y") && parts.length == 4) {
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
        super.show();
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        System.out.println(TerminalHelper.ANSI_RED + "WATCH OUT! Meteor incoming!" + TerminalHelper.ANSI_RESET);
        System.out.println(TerminalHelper.ANSI_YELLOW + context.getIncomingHit() + TerminalHelper.ANSI_RESET);
        if(target.getPosition()==1){
            System.out.println("Type \"next\" to roll the dices and discover your destiny:");
            ResolvingCard.setReady();
        }
        else{
            System.out.println("Wait for the leader to roll the dices.");
        }
    }

    @Override
    public void penalty() { //TODO stampare il risultato dei dadi?
        super.penalty();
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        System.out.println(TerminalHelper.ANSI_YELLOW + "Meteor: ");
        System.out.println(context.getIncomingHit() + TerminalHelper.ANSI_RESET);
        System.out.println("Alright squad, here's the situation:");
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
                System.out.println(TerminalHelper.ANSI_RED + "This component won't survive the swarm." + TerminalHelper.ANSI_RESET);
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
