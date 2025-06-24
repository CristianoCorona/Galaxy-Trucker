package it.polimi.ingsw.app.server.model.cards;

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
    private boolean hasBeenDefeated = false;
    private int count = 0;
    private int currPlayerPower = 0;
    private final List<Component> usedDoubleCannons = new ArrayList<>();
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
        context.solveChoice(player, choice, row_battery, col_battery, row_target, col_target, num);
        if(choiceForHit){
            if(!choice){
                player.setShipSafe(false);
                player.setChoiceNeeded(false);
                return;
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
                return;
            }
        }
        Optional<Component> currentDoubleCannon;
        //player must get something within the grid
        currentDoubleCannon = player.getShip().getFromGrid(row_target,col_target);
        //Exceptions
        if (currentDoubleCannon.isEmpty()) throw new EmptyExc();

        if(!currentDoubleCannon.get().getComponentCode().equals("DoubleCannon")){ //the player is trying to boost is power with a wrong component
            throw new InvalidComponentExc("Not a DoubleCannon");
        }

        if(usedDoubleCannons.contains(currentDoubleCannon.get())) throw new InvalidComponentExc("This DoubleCannon has already been used");
        //
        Choice.BATTERY_CHOICE.handle(game,player,choice,row_battery,col_battery,row_target,col_target,num); //use battery
        currPlayerPower+=currentDoubleCannon.get().getPrimaryInfo();
        usedDoubleCannons.add(currentDoubleCannon.get());
        if(!Choice.BATTERY_CHOICE.canStillDecide(player, usedDoubleCannons)){ //if player cannot improve his strength anymore
            context.setCurrentContextType(ContextType.CRITERION);
            player.setChoiceNeeded(false);
            effect();
            return;
        }
    }

    @Override
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(choice){ //player wants the prize
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            player.addCredits(rewardCredits);
            return;
        }
        //whether the player accepts, we can now move to the next player
        player.setChoiceNeeded(false);
        count++;
        resetInternalState();
        context.setCurrentContextType(ContextType.SETUP);
        effect();
    }

    @Override
    public void setUp() {
        try{
            currentPlayer = game.getActive_players().get(count); //starting from the first player
        }
        catch (IndexOutOfBoundsException e){ //every player has faced the card: time to attack losers
            context.setPlayersInvolved(losers);
            count=0; //used to iterate over the hit list
            context.setCurrentContextType(ContextType.ATTACK);
            effect();
            return;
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
        currPlayerPower=results.get(currentPlayer.getRocket().getColor());
        if(currentPlayer.getChoiceNeeded()){
            context.setChoice(Choice.BATTERY_CHOICE);
            context.setCurrentContextType(ContextType.CHOICE);
        }
    }

    @Override
    public void choice() {
        if(choiceForHit){
            //every Player chose; compute attack result
            choiceForHit=false;
            context.setCurrentContextType(ContextType.PENALTY);
            effect();
            return;
        }
        //Criterion context: player is satisfied with his strength
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    @Override
    public void criterion() {
        if(currPlayerPower>strength){ //player wins
            if(!hasBeenDefeated) { //first player to win! He can choose to take the reward
                hasBeenDefeated = true;
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.YESORNO_CHOICE);//does the player want to claim the reward?
                return;
            }
            else{  //card has already been beaten;player it's safe tho
                count++;
                resetInternalState();
                context.setCurrentContextType(ContextType.SETUP);
                effect();
                return;
            }
        }
        else{
            if(currPlayerPower<strength) { //player loses
                losers.add(currentPlayer);
            }
            //in both cases (tie or loss) we move to the next player
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
            effect();
        }
    }


    @Override
    public void attack() {
        try{
            Hit currentHit = hitPenalties.get(count);
            context.setIncomingHit(currentHit);
            List<Player> choosers = new ArrayList<>();
            int dices_result = context.getPlayersInvolved().getFirst().rollDices();
            for (Player player : context.getPlayersInvolved()) { //todo: might be synchronized
                Optional<Component> target = currentHit.getOrientation().getHitComponent(player.getShip(),dices_result); //todo: implement in player/ship
                if(target.isEmpty()) player.setShipSafe(true); //if the hit missed, the player is safe
                else{
                    targets.put(player.getRocket().getColor(),target.get());
                    if(currentHit.requiresChoice(player,target.get())) {
                        choiceForHit = true;
                        choosers.add(player);
                    }
                }
            }
            if(choiceForHit){
                //set involved players: who has a choice? Only player with choiceNeeded (set by the hit method)
                context.setPlayersInvolved(choosers);
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.BATTERY_CHOICE);
                return;
            }
            else{ //no one has to choose
                context.setCurrentContextType(ContextType.PENALTY);
                effect();
            }
        }
        catch (IndexOutOfBoundsException e){ //Every hit has been processed
            context.setCurrentContextType(ContextType.END);
        }

    }

    @Override
    public void penalty() {
            context.setCurrentPenalty(new Penalty(game,0,targets, PenaltyType.HIT,null));
            context.setPlayersInvolved(losers);
            context.applyPenalty();
            //Reset
            targets.clear();
            losers.clear();
            //Next hit
            count++;
            context.setCurrentContextType(ContextType.ATTACK);
            effect();
    }

    @Override
    public void end() {
        for (Player player : game.getActive_players()){
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0 || player.isLapped(game.getActive_players().size())){
                game.handleLoss(player.getRocket().getColor());
            }
        }
        context.reset();
        //todo: logic for game-state system
    }

    public void resetInternalState(){
        currPlayerPower=0;
        usedDoubleCannons.clear();
        currentPlayer=null;
    }

    @Override
    public void reward() {
    }
}


