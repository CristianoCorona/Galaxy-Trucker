package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.*;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

import static java.util.Arrays.stream;

public class CombatZone extends Card{
    private final List<CriterionType> criterion;
    private final List<Penalty> penalties;
    private int count=0;
    private int positionalCount=1;
    private Player currPlayer=null;
    private Player looser=null;
    private int currPlayerResult=0;
    private int min_result=100;
    private int toLoose=0;
    private boolean criterionChoice=true;
    private final List<Component> usedComponent = new ArrayList<>();


    @JsonCreator
    public CombatZone(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings, 
            @JsonProperty("criterion") List<CriterionType> criterion, 
            @JsonProperty("penalties") List<Penalty> penalties,
            @JsonProperty("image") String image
            ){
        super("CombatZone", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.criterion = criterion;
        this.penalties = penalties;
    }

    @Override
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(criterionChoice) {
            Optional<Component> target = player.getShip().getFromGrid(row_target, col_target);
            if (target.isPresent() && !usedComponent.contains(target.get())) {
                context.solveChoice(player, choice, row_battery, col_battery, row_target, col_target, num);
                usedComponent.add(target.get());
                currPlayerResult += target.get().getPrimaryInfo();
                if (context.getChoice().canStillDecide(player, usedComponent)) {
                    return;
                } else { //last available choice for the player
                    player.setChoiceNeeded(false);
                    context.setCurrentContextType(ContextType.SHOW);
                }
            } else {
                throw new InvalidComponentExc("Invalid choice");
            }
        }
        else{ //choice is to avoid getting hit
            if(context.getChoice().equals(Choice.BATTERY_CHOICE)) { //hit penalty context
                if (choice) {
                    player.setShipSafe(true);
                } else {
                    player.setShipSafe(false);
                }
                player.setChoiceNeeded(false);
                context.setCurrentContextType(ContextType.PENALTY);
                effect();
            }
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

        toLoose -= num;
        if (toLoose <= 0 || !(context.getChoice().canStillDecide(player,new ArrayList<>()))) { //if he paid his debt or he cannot pay anymore, we can move on to the next criterion
            player.setChoiceNeeded(false);
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
        }
    }

    @Override
    public void setUp() {
        try {
            CriterionType currentCriterion = criterion.get(count);
            Penalty currentPenalty = penalties.get(count);
            List<Player> players = new ArrayList<Player>(game.getActive_players());
            context.setPlayersInvolved(players); //everyone is involved in the criterion evaluation
            context.setCurrentCriterion(currentCriterion);
            context.setCurrentPenalty(currentPenalty);
            if(currentPenalty.getPenaltyType().equals(PenaltyType.HIT)){
                context.setIncomingHit(currentPenalty.getHit());
            }
            context.setCurrentContextType(ContextType.SHOW);
            return;
        }
        catch (IndexOutOfBoundsException e) { //card has been resolved
            context.setCurrentContextType(ContextType.END);
            effect();
            return;
        }
    }

    @Override
    public void show() {
        try {
            currPlayer = game.getActive_players().get(positionalCount); //Not sure this works...should I use the position field?
            ArrayList<Player> playerInvolved = new ArrayList<>();
            playerInvolved.add(currPlayer);
            context.setPlayersInvolved(playerInvolved);
            currPlayerResult = context.evaluateCriterion().get(currPlayer); //from the results map I get the only value available
            if (currPlayer.getChoiceNeeded()) { //in computeCriterion() method in Player, the boolean is set coherently
                criterionChoice = true;
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.BATTERY_CHOICE); //they can improve their score using batteries
            } else {
                context.setCurrentContextType(ContextType.CRITERION);
                effect();
            }
        }
        catch (IndexOutOfBoundsException e) { //every player has been evaluated; we can penalize the looser
            List<Player> player = new ArrayList<>();
            player.add(looser);
            context.setPlayersInvolved(player);
            if(context.getCurrentPenalty().getPenaltyType().equals(PenaltyType.HIT)){
                context.setCurrentContextType(ContextType.ATTACK);
            }
            else {
                context.setCurrentContextType(ContextType.PENALTY);
            }        }

    }

    @Override
    public void criterion() {
        if (currPlayerResult < min_result) { //if there's a tie, we won't update the looser
            min_result = currPlayerResult;
            looser = currPlayer;
            positionalCount++;
            usedComponent.clear();
            context.setCurrentContextType(ContextType.SHOW);
            effect();
        }
    }

    @Override
    public void penalty() {
        ArrayList<Player> playerInvolved = new ArrayList<>();
        playerInvolved.add(looser);
        context.applyPenalty(); //for HIT we'll move to validation and from validation to setup!
        if(context.getCurrentPenalty().getPenaltyType().equals(PenaltyType.FLIGHT_DAYS)){
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
        }
        else {
            toLoose=penalties.get(count).getToLoose();
            context.getCurrentPenalty().getPenaltyType().setCorrectChoice(context);
        }
    }

    @Override
    public void choice() {
        if (criterionChoice) {
            criterionChoice = false;
            currPlayer.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.CRITERION);
            effect();
        }
    }

    @Override
    public void attack() {
        int dices_result = looser.rollDices();
        Optional<Component> target = context.getIncomingHit().getOrientation().getHitComponent(looser.getShip(),dices_result);
        if(target.isEmpty()) looser.setShipSafe(true); //if the hit missed, the player is safe
        else{
            if(context.getIncomingHit().requiresChoice(looser,target.get())) {
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.BATTERY_CHOICE);
                return;
            }
            else {
                context.setCurrentContextType(ContextType.PENALTY);
                effect();
            }
        }

    }

    @Override
    public void end() {
        for (Player player : game.getActive_players()){
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0||player.isLapped(game.getActive_players().size())){
                game.handleLoss(player.getRocket().getColor());
            }
        }

        game.getCurr_state().advanceAndStart(game); //TODO da tenere
    }

    @Override
    public void reward() {
    }

    private void resetInternalState(){
        positionalCount=0;
        toLoose=0;
        currPlayerResult=0;
        currPlayer=null;
        looser=null;
        min_result=100;
        return;
}






}
