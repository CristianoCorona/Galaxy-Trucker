package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AbandonedShip extends Card{
    private int count=0;
    private boolean anybodyLanded = false;
    private int currPlayerLostCrew=0;
    private Player currPlayer=null;

    @JsonCreator
    public AbandonedShip(
            //@JsonProperty("name") String name,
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
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(choice){ //player wants to land
            anybodyLanded = true;
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            context.setCurrentPenalty(new Penalty(game,lostThings,null,PenaltyType.CREW_LOSS,null));
            context.applyPenalty();
        }
        else{ //next player
            player.setChoiceNeeded(false);
            count++;
            context.setCurrentContextType(ContextType.SETUP);
            effect();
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
        if(currPlayerLostCrew>=lostThings){ //player has paid is debt; time to reward
            player.addCredits(rewardCredits);
            player.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.END);
            effect();
        }
    }

    @Override
    public void setUp() {
        try {
            List<Player> involvedPlayers = new ArrayList<>();
            currPlayer = game.getActive_players().get(count);
            involvedPlayers.add(currPlayer);
            context.setPlayersInvolved(involvedPlayers); //players have to choose if they want to land
            context.setCurrentContextType(ContextType.CRITERION);
        }
        catch(IndexOutOfBoundsException e){
            context.setCurrentContextType(ContextType.END);//nobody landed
            effect();
        }
    }

    @Override
    public void criterion() {
        if(currPlayer.computeCriterion(CriterionType.CREW_NUMBER)<lostThings) { //player cannot get the reward
            count++;
            context.setCurrentContextType(ContextType.SETUP);
        }
        else{ //he might land if he wants to
            currPlayer.setChoiceNeeded(true);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);
        }
    }

    @Override
    public void end() {
        if(anybodyLanded){
            if(currPlayer.isLapped(game.getActive_players().size())) game.handleLoss(currPlayer.getRocket().getColor()); //the player who landed is the active one
        }
        context.reset();
        //todo: game-state logic
    }

    @Override
    public void show() {
    }

    @Override
    public void attack() {
    }

    @Override
    public void choice() {
    }

    @Override
    public void penalty() {
    }

    @Override
    public void reward() {
    }
}
