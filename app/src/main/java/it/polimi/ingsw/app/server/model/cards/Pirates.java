package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public class Pirates extends Card {
    private final List<Hit> hitPenalties;
    private final int strength;
    private int count = 0;
    private int currPlayerPower = 0;
    private Player currentPlayer = null;
    private final List<Player> losers = new ArrayList<>();
    private final HashMap<PlayerColor,Component> targets = new HashMap<>();
    private boolean choiceForHit=false;

    @JsonCreator
    public Pirates(
           @JacksonInject Game game,
           @JacksonInject Context context, 
           @JsonProperty("level") int level, 
           @JsonProperty("lostDays") int lostDays, 
           @JsonProperty("rewardCredits") int rewardCredits, 
           @JsonProperty("lostThings") int lostThings, 
           @JsonProperty("hitPenalties") List<Hit> hitPenalties, 
           @JsonProperty("strength") int strength,
           @JsonProperty("image") String image
            ){
        super("Pirates", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.hitPenalties = hitPenalties;
        this.strength = strength;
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
            context.setChoice(Choice.CREW_CHOICE);
            effect();
        }
    }

    @Override
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(choice){ //player wants the prize
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            player.addCredits(rewardCredits);
            super.reward();
        }
        //whether the player accepts, we can now penalize loosing players (Pirates have been beaten)
        player.setChoiceNeeded(false);
        if(!losers.isEmpty()){ //is there anyone that lost?
            context.setPlayersInvolved(losers);
            context.setCurrentContextType(ContextType.ATTACK);
        } else {
            context.setCurrentContextType(ContextType.END);
            effect();
        }
    }

    @Override
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        //used as "hit choice" to solve client bug
        context.setChoice(Choice.BATTERY_CHOICE);
        handleBatteryChoice(game,player,choice,row_battery,col_battery,row_target,col_target,num);
    }

    @Override
    public void setUp() {
        currPlayerPower = 0;
        try{
            currentPlayer = game.getActive_players().get(count); //starting from the first player
        }
        catch (IndexOutOfBoundsException e){ //nobody won: time to attack losers
            if(!losers.isEmpty()){
                context.setPlayersInvolved(losers);
                count = 0; //used to iterate over the hit list
                context.setCurrentContextType(ContextType.ATTACK);
                return;
            }else{ //everyone tied
                context.setCurrentContextType(ContextType.END);
                effect();
                return;
            }
        }
        //setting player involved
        List<Player> playersInvolved = new ArrayList<Player>();
        playersInvolved.add(currentPlayer);
        context.setPlayersInvolved(playersInvolved);
        //setting Criterion and Reward
        context.setCurrentCriterion(CriterionType.CANNON_POWER);
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        HashMap<PlayerColor,Integer> results;
        results=context.evaluateCriterion();
        EffectUpdater.setCriterionResult(results);
        super.criterion();
        currPlayerPower=results.get(currentPlayer.getRocket().getColor())/10;
        if(currPlayerPower > strength){ //no need to choose, Pirates have been beaten
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);
        }
        else{
            if(currentPlayer.getChoiceNeeded()){ //player might improveCriterion and (maybe) beat pirates or save himself
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.BATTERY_CHOICE);
                return;
            } else{
                context.setCurrentContextType(ContextType.CRITERION);
                effect();
            }
        }
    }

    @Override
    public void choice() {
        if(context.getChoice().equals(Choice.BATTERY_CHOICE)){ //improve choice
            //let's see if he managed to win/tie
            context.setCurrentContextType(ContextType.CRITERION);
        } else {
            //time to actually hit
            context.setCurrentContextType(ContextType.PENALTY);
        }
        effect();
    }

    @Override
    public void criterion() {
        if(currentPlayer.getCannonPower()>strength){ //player wins with cannon power after improvement (incremented by player method improveCriterion)
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);//does the player want to claim the reward?
            return;
        }
        else{
            if(currentPlayer.getCannonPower()<strength) { //player loses
                losers.add(currentPlayer);
            }
            //in both cases (tie or loss) we move to the next player
            count++;
            context.setCurrentContextType(ContextType.SETUP);
        }
    }


    @Override
    public void attack() {
        try{
            targets.clear(); //cyclic reset after penalty
            choiceForHit = true;
            context.setPlayersInvolved(losers);
            Hit currentHit = hitPenalties.get(count++);
            context.setIncomingHit(currentHit);
            List<Player> choosing = new ArrayList<>();
            boolean sent = false;
            int dices_result = context.getPlayersInvolved().getFirst().rollDices();//all the active players are facing the hit in principle
            System.out.println("dices_result: " + dices_result); //server print for logging
            ArrayList<Player> playersInvolved = new ArrayList<>(losers);
            for (Player player : playersInvolved) {
                Optional<Component> target = currentHit.getOrientation().getHitComponent(player.getShip(),dices_result);
                if(target.isEmpty()) player.setShipSafe(true); //if the hit missed, the player is safe
                else{
                    targets.put(player.getRocket().getColor(),target.get());
                    if(currentHit.requiresChoice(player,target.get())) { //this method sets choiceNeeded and shipSafe for player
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
                context.setChoice(Choice.CREW_CHOICE); //used as "hit" choice
                return;
            }
            else{ //no one has to choose
                context.setCurrentContextType(ContextType.PENALTY);
                context.setPlayersInvolved(playersInvolved);
            }
        }
        catch (IndexOutOfBoundsException e){ //Every hit has been processed
            context.setCurrentContextType(ContextType.END);
            effect();
        }

    }

    @Override
    public void penalty() {
            super.penalty();
            List<Player> playersInvolved = new ArrayList<>();
            for(Player player: losers){
                if(!player.getShipSafe()){ //if he is safe
                    playersInvolved.add(player);  //it's not involved in the penalization
                }
            }
            context.setCurrentPenalty(new Penalty(game,0,targets, PenaltyType.HIT,null));
            context.setPlayersInvolved(playersInvolved);
            context.setCurrentContextType(ContextType.ATTACK); //where I want to go back after validation (included in applyPenalty)
            context.applyPenalty();
    }

    @Override
    public void end() {
        super.end();
        List<Player> totalPlayers = new ArrayList<>(game.getActive_players());
        for (Player player : totalPlayers) {
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0||player.isLapped(game.getActive_players().size())){
                game.handleLoss(player.getRocket().getColor());
            }
        }
        game.orderActivePlayers();
        game.getCurr_state().advanceAndStart(game);
    }

    @Override
    public void reward() {
    }
}


