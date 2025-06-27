package it.polimi.ingsw.app.server.model.cards;

import com.fasterxml.jackson.annotation.JacksonInject;
import it.polimi.ingsw.app.networking.EffectUpdater;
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
    private Player currentPlayer=null;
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
        if(currentPlayer.computeCriterion(CriterionType.CREW_NUMBER)==0 || currPlayerLostCrew>=lostThings){ //if the player has no crewmates or he has paid his debt
            player.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.SETUP); //next player
            effect();
        }
    }

    @Override
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        player.setChoiceNeeded(false);
        if(choice){ //player wants the prize
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            player.addCredits(rewardCredits);
            context.setCurrentContextType(ContextType.REWARD);
            super.reward();
            return;
        }
        else{ //straight to end of the card (Slavers have been defeated)
            context.setCurrentContextType(ContextType.END);
            effect();
        }
        //whether the player accepts, we can now move to the next player
    }

    @Override
    public void setUp() {
        try{
            currPlayerLostCrew=0;
            currentPlayer = game.getActive_players().get(count++); //starting from the first player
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
        super.criterion();
        HashMap<PlayerColor,Integer> results;
        results=context.evaluateCriterion();
        EffectUpdater.setCriterionResult(results);
        int currPlayerPower = results.get(currentPlayer.getRocket().getColor()) / 10;
        if(currPlayerPower >lostThings){
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);
            return;
        }
        else{
            if(currentPlayer.getChoiceNeeded()) { //criterion can be improved
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.BATTERY_CHOICE);
                return;
            } else{ //let's discover whether it's a tie or a loss
                context.setCurrentContextType(ContextType.CRITERION);
                effect();
            }
        }
    }

    @Override
    public void choice() { //player is satisfied with his strength
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    public void criterion() {
        if(currentPlayer.getCannonPower()>strength){ //player wins (after improving his Criterion, otherwise we would have already noticed
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);//does the player want to claim the reward?
            return;
        }
        else {
            if(currentPlayer.getCannonPower()<strength){
                context.setCurrentContextType(ContextType.CHOICE);
                context.setChoice(Choice.CREW_CHOICE);
                return;
            }
            else { //tie
                context.setCurrentContextType(ContextType.SETUP);
            }
        }
    }

    @Override
    public void penalty() {
    }

    @Override
    public void end() {
        super.end();
        List<Player> lost = new ArrayList<>();
        for (Player player : game.getActive_players()){
            if(player.computeCriterion(CriterionType.CREW_NUMBER)==0 || player.isLapped(game.getActive_players().size())){
                lost.add(player);
            }
        }
        for(Player defeated:lost)
            game.handleLoss(defeated.getRocket().getColor());
        game.orderActivePlayers();
        game.getCurr_state().advanceAndStart(game);
    }

    @Override
    public void reward() {
        context.setCurrentContextType(ContextType.END);
        effect();
    }

    @Override
    public void attack() {
    }

}

