package it.polimi.ingsw.app.server.model.cards;

import com.fasterxml.jackson.annotation.JacksonInject;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.*;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public class Slavers extends Card{
    private final int strength;
    private int count=0;
    private int currPlayerPower=0;
    private final List<Component> usedDoubleCannons=new ArrayList<>();
    private Player currentPlayer=null;
    private boolean hasBeenDefeated = false;
    private int currPlayerLostCrew = 0;

    @JsonCreator
    public Slavers(
            @JacksonInject Game game,
            @JacksonInject Context context,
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
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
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
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        Optional<Component> cabin;

        cabin = player.getShip().getFromGrid(row_target,col_target);

        //Exceptions
        if(cabin.isEmpty()) throw new EmptyExc();

        if(!cabin.get().getComponentCode().equals("Cabin")){ //the player is trying to boost is power with a wrong component
            throw new InvalidComponentExc("Not a Cabin");
        }

        if(cabin.get().getPrimaryInfo()<num) {
            throw new InvalidComponentExc("Not enough Crewmates!");
        }

        context.solveChoice(player,choice,row_battery,col_battery,row_target,col_target,num);
        currPlayerLostCrew+=num;
        if(!context.getChoice().canStillDecide(player,null) || currPlayerLostCrew>=lostThings){ //if the player has no crewmates or he has paid his debt
            player.setChoiceNeeded(false);
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
            effect();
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
            context.setCurrentContextType(ContextType.END);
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
    public void choice() { //player is satisfied with his strength
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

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
                context.setCurrentContextType(ContextType.PENALTY);
                effect();
                return;
            }
            //tie: moving to the next player
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
            effect();
        }
    }

    @Override
    public void penalty() {
        context.setCurrentPenalty(new Penalty(game,lostThings,null, PenaltyType.CREW_LOSS,null));
        context.applyPenalty();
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

    private void resetInternalState() {
        currPlayerPower=0;
        usedDoubleCannons.clear();
        currentPlayer=null;
        currPlayerLostCrew = 0;
    }

    @Override
    public void attack() {
    }
    @Override
    public void reward() {
    }
}

