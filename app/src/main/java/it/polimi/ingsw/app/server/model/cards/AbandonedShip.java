package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public class AbandonedShip extends Card{
    private int count=0;
    private boolean anybodyLanded = false;
    private int currPlayerLostCrew=0;
    private Player currPlayer=null;

    @JsonCreator
    public AbandonedShip(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
            ){
        super("AbandonedShip", game, context, level, lostDays, rewardCredits, lostThings,image);
    }

    @Override
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        anybodyLanded = true;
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
        super.criterion();
        Map<PlayerColor,Integer> result = context.evaluateCriterion();
        EffectUpdater.setCriterionResult(result);
        if(currPlayerLostCrew>=lostThings){ //player has paid is debt; time to reward
            player.addCredits(rewardCredits);
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            player.setChoiceNeeded(false);
            super.reward();
            context.setCurrentContextType(ContextType.REWARD);
        }
    }

    @Override
    public void setUp() {
        super.setUp();
        try {
            List<Player> involvedPlayers = new ArrayList<>();
            currPlayer = game.getActive_players().get(count);
            involvedPlayers.add(currPlayer);
            context.setPlayersInvolved(involvedPlayers); //players have to choose if they want to land
            context.setCurrentContextType(ContextType.CRITERION);
            context.setCurrentCriterion(CriterionType.CREW_NUMBER);
            effect();
        }
        catch(IndexOutOfBoundsException e){
            context.setCurrentContextType(ContextType.END);//nobody landed
            effect();
        }
    }

    @Override
    public void criterion() {
        super.criterion();
        Map<PlayerColor,Integer> result = context.evaluateCriterion();
        EffectUpdater.setCriterionResult(result);
        if(currPlayer.computeCriterion(CriterionType.CREW_NUMBER)<lostThings) { //player cannot get the reward
            count++;
            context.setCurrentContextType(ContextType.SETUP);
        }
        else{ //he might land if he wants to
            currPlayer.setChoiceNeeded(true);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.CREW_CHOICE);
        }
    }

    @Override
    public void choice() {
        currPlayer.setChoiceNeeded(false);
        count++;
        context.setCurrentContextType(ContextType.SETUP);
        effect();
    }

    @Override
    public void reward() {
        context.setCurrentContextType(ContextType.END);
        effect();
    }

    @Override
    public void end() {
        super.end();
        if(anybodyLanded){
            if(currPlayer.isLapped(game.getActive_players().size())||currPlayer.computeCriterion(CriterionType.CREW_NUMBER)==0) game.handleLoss(currPlayer.getRocket().getColor()); //the player who landed is the active one
        }
        game.getCurr_state().advanceAndStart(game);
    }

    @Override
    public void show() {
    }

    @Override
    public void attack() {
    }

    @Override
    public void penalty() {
    }
}
