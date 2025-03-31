package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class MeteorSwarm extends Card {
    private final List<Hit> incomingMeteors;
    private Hit currentMeteor;
    private int count;
    private final HashMap<Player,Component> targets;

    public MeteorSwarm(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings,  List<Hit> incomingMeteors) {
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
        this.incomingMeteors = incomingMeteors;
        currentMeteor = null;
        count =0;
        targets = new HashMap<>();
    }

    @Override
    public void handleDecision(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target) {
        Player player = game.getPlayerByColor();
        if(!choice){
            player.setShipSafe(false);
            player.setChoiceNeeded(false);
            return;
        }
        else{
            try{
                player.useBattery(row_battery,col_battery);
                player.setShipSafe(true);
                player.setChoiceNeeded(false);
            }
            catch(); //todo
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
        context.setCurrentPenalty(PenaltyType.HIT);
        context.setIncomingHit(currentMeteor);
        targets.clear();
        //the first player can roll the dice
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.add(game.getActivePlayers().getFirst());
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
        context.setCurrentContextType(ContextType.ATTACK);
        int dices_result = context.getPlayersInvolved().getFirst().rollDices();
        //all the active players are getting hit
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.addAll(game.getActivePlayers());
        for (Player player : playersInvolved) { //todo: might be synchronized
            Optional<Component> target = player.getShip().getHitComponent(currentMeteor.getOrientation(),dices_result); //todo: implement in player/ship
            if(target.isEmpty()) player.setShipSafe(true); //if the hit missed, the player is safe
            else{
                targets.put(player,target.get());
                if(currentMeteor.requiresChoice(player,target.get())) {
                    sent = true;
                }
            }
        }
        if(sent){
            //set involved players: who ahs a choice?
            context.setCurrentContextType(ContextType.CHOICE);
            return;
        }
        else{ //no one has to choose
            context.setCurrentContextType(ContextType.PENALTY);
            effect();
        }
    }

    @Override
    public void choice() {
        //the view of the last player to choose calls the effect() method
        //every player has decided
        context.setCurrentContextType(ContextType.PENALTY);
        effect();
    }

    @Override
    public void penalty() {
        for(Player player : context.getPlayersInvolved()){
            if(!player.getShipSafe()){
                Component target = targets.get(player);
                player.getShip().destroyComponent(target.getRow(),target.getCol());
            }
            //todo->state shift to validation + return in SETUP (incrementing count,...)
        }
    }

    @Override
    public void end() {
        for (Player player : game.getActivePlayers()){
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0){
                game.endFlight(player);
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
