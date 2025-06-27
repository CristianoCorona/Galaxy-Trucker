package it.polimi.ingsw.app.server.model.cards;


import it.polimi.ingsw.app.networking.EffectUpdater;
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
    private final HashMap<PlayerColor,Component> targets;

    @JsonCreator
    public MeteorSwarm(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings,  
            @JsonProperty("incomingMeteors") List<Hit> incomingMeteors,
            @JsonProperty("image") String image
            ){
        super("MeteorSwarm", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.incomingMeteors = incomingMeteors;
        currentMeteor = null;
        count =0;
        targets = new HashMap<>();
    }

    @Override
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        context.solveChoice(player, choice, row_battery, col_battery,row_target,col_target, num);
        if(!choice){
            player.setShipSafe(false);
            player.setChoiceNeeded(false);
        }
        else{
            player.setShipSafe(true);
            player.setChoiceNeeded(false);
        }
        List<Player> playersInvolved = context.getPlayersInvolved();
        playersInvolved.remove(player);
        context.setPlayersInvolved(playersInvolved);
        if(playersInvolved.isEmpty()){ //no more choices to make
            effect();
        }
    }

    @Override
    public void setUp() {
        super.setUp();
        try {
            currentMeteor = incomingMeteors.get(count++);
        }
        catch (IndexOutOfBoundsException e) {
            //Every meteor has been processed
            context.setCurrentContextType(ContextType.END);
            effect();
            return;
        }
        //set meteor
        context.setIncomingHit(currentMeteor);
        targets.clear();
        //the first player can roll the dice
        ArrayList<Player> playersInvolved = new ArrayList<>(game.getActive_players());
        context.setPlayersInvolved(playersInvolved);
        //move on
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        //leader wants to roll dices and face the meteor
        super.show();
        context.setCurrentContextType(ContextType.ATTACK);
        effect();
    }

    @Override
    public void attack() {
        super.attack();
        List<Player> choosing = new ArrayList<>();
        boolean sent = false;
        int dices_result = context.getPlayersInvolved().getFirst().rollDices();//all the active players are facing the hit in principle
        System.out.println("dices_result: " + dices_result); //server print for logging
        ArrayList<Player> playersInvolved = new ArrayList<>(game.getActive_players());
        for (Player player : playersInvolved) {
            Optional<Component> target = currentMeteor.getOrientation().getHitComponent(player.getShip(),dices_result);
            if(target.isEmpty()) player.setShipSafe(true); //if the hit missed, the player is safe
            else{
                targets.put(player.getRocket().getColor(),target.get());
                if(currentMeteor.requiresChoice(player,target.get())) { //this method sets choiceNeeded and shipSafe for player
                    sent = true;
                    choosing.add(player);
                }
            }
        }
        EffectUpdater.setHitComponent(targets);
        super.attack(); //observer
        if(sent){ //is there anyone with a choice?
            //set involved players: who has a choice?
            context.setPlayersInvolved(choosing);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.BATTERY_CHOICE);
            return;
        }
        else{ //no one has to choose
            context.setCurrentContextType(ContextType.PENALTY);
            context.setPlayersInvolved(playersInvolved);
        }
    }

    @Override
    public void choice() {
        context.setCurrentContextType(ContextType.PENALTY);
        effect();
    }

    @Override
    public void penalty() {
        List<Player> playersInvolved = new ArrayList<>();
        for(Player player: game.getActive_players()){
            if(!player.getShipSafe()){ //if he is safe
                playersInvolved.add(player);  //it's not involved in the penalization
            }
        }
        context.setPlayersInvolved(playersInvolved);
        context.setCurrentContextType(ContextType.SETUP); //we want to move there after the hit penalization
        super.penalty(); //enqueue this phase in the effectUpdater
        context.setCurrentPenalty(new Penalty(game,0,targets, PenaltyType.HIT,null));
        context.applyPenalty();
    }

    @Override
    public void end() {
        super.end();
        List<Player> totalPlayers = new ArrayList<>(game.getActive_players());
        for (Player player : totalPlayers) {
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0){
                game.handleLoss(player.getRocket().getColor());
            }
        }
        game.orderActivePlayers();
        game.getCurr_state().advanceAndStart(game);
    }

    @Override
    public void criterion() {
    }

    @Override
    public void reward() {
    }
}
