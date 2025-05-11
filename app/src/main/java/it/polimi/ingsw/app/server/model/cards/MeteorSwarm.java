package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class MeteorSwarm extends Card {
    private final List<Hit> incomingMeteors;
    private Hit currentMeteor;
    private int count;
    private final HashMap<Player,Component> targets;

    @JsonCreator
    public MeteorSwarm(
            @JsonProperty("name") String name, 
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings,  
            @JsonProperty("incomingMeteors") List<Hit> incomingMeteors
            ){
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
        this.incomingMeteors = incomingMeteors;
        currentMeteor = null;
        count =0;
        targets = new HashMap<>();
    }

    @Override
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        context.solveChoice(player, choice, row_battery, col_battery,row_target,col_target, num);
        if(!choice){
            player.setShipReady(false);
            player.setChoiceNeeded(false);
            return;
        }
        else{
            player.setShipReady(true);
            player.setChoiceNeeded(false);
        }
        player.setChoiceNeeded(false);
        List<Player> playersInvolved = context.getPlayersInvolved();
        playersInvolved.remove(player);
        context.setPlayersInvolved(playersInvolved);
        if(playersInvolved.isEmpty()){ //no more choices to make
            effect();
        }
    }

    @Override
    public void setUp() {
        try {
            currentMeteor = incomingMeteors.get(count);
        }
        catch (IndexOutOfBoundsException e) {
            //Every meteor has been processed
            context.setCurrentContextType(ContextType.END);
            effect();
        }
        //set meteor
        context.setIncomingHit(currentMeteor);
        targets.clear();
        //the first player can roll the dice
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.add(game.getActive_players().getFirst());
        context.setPlayersInvolved(playersInvolved);
        //move on
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        //leader wants to roll dices and face the meteor
        context.setCurrentContextType(ContextType.ATTACK);
        effect();
    }

    @Override
    public void attack() {
        boolean sent = false;
        int dices_result = context.getPlayersInvolved().getFirst().rollDices();
        //all the active players are getting hit
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.addAll(game.getActive_players());
        for (Player player : playersInvolved) { //todo: might be synchronized
            Optional<Component> target = currentMeteor.getOrientation().getHitComponent(player.getShip(),dices_result); //todo: implement in player/ship
            if(target.isEmpty()) player.setShipReady(true); //if the hit missed, the player is safe
            else{
                targets.put(player,target.get());
                if(currentMeteor.requiresChoice(player,target.get())) {
                    sent = true;
                }
            }
        }
        if(sent){
            //set involved players: who has a choice?
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.BATTERY_CHOICE);
            return;
        }
        else{ //no one has to choose
            context.setCurrentContextType(ContextType.PENALTY);
            effect();
        }
    }

    @Override
    public void choice() {
        context.setCurrentContextType(ContextType.PENALTY);
        effect();
    }

    @Override
    public void penalty() {
        context.setPlayersInvolved(game.getActive_players());
        context.setCurrentPenalty(new Penalty(game,0,targets, PenaltyType.HIT,null));
        context.applyPenalty();
    }

    @Override
    public void end() {
        for (Player player : game.getActive_players()){
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0){
                game.handleLoss(player.getRocket().getColor());
            }
        }
        context.reset();
        //todo: logic for game-state system
    }

    @Override
    public void criterion() {
    }

    @Override
    public void reward() {
    }
}
