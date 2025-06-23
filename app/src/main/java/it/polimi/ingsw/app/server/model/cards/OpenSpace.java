package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OpenSpace extends Card {

    private int count;
    private Player currentPlayer;
    private final HashSet<Component> usedDoubleEngines;

    @JsonCreator
    public OpenSpace(
           @JacksonInject Game game,
           @JacksonInject Context context, 
           @JsonProperty("level") int level, 
           @JsonProperty("lostDays") int lostDays, 
           @JsonProperty("rewardCredits") int rewardCredits, 
           @JsonProperty("lostThings") int lostThings,
           @JsonProperty("image") String image
            ){
        super("OpenSpace", game,context, level, lostDays, rewardCredits, lostThings, image);
        count=0; //I start from the first player; active players needs to be ordered when we start card resolution
        currentPlayer = null;
        usedDoubleEngines=new HashSet<>();
    }

    @Override
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(player.getShip().getFromGrid(row_target,col_target).isEmpty() || !player.getShip().getFromGrid(row_target,col_target).get().getComponentCode().equals("DoubleEngine")) throw new InvalidComponentExc("Not a DoubleEngine");

        context.solveChoice(player,choice,row_battery,col_battery,row_target,col_target,num);
        player.improveCriterion(row_target,col_target,row_battery,col_battery);
        usedDoubleEngines.add(player.getShip().getFromGrid(row_target,col_target).get());
        if(usedDoubleEngines.equals(currentPlayer.getShip().getComponents_map().get("DoubleEngine"))||!currentPlayer.hasBatteries()){
            effect(); //forced to move to the next phase
        }
    }

    @Override
    public void setUp() {
        super.setUp(); //TODO inserire ovunque
        //setting players
        try{
            currentPlayer = game.getActive_players().get(count); //starting from the first player
        }
        catch (IndexOutOfBoundsException e){ //active players are finished
            context.setCurrentContextType(ContextType.END);
            effect();
            return;
        }
        usedDoubleEngines.clear();
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.add(currentPlayer);
        context.setPlayersInvolved(playersInvolved);
        //setting Criterion
        context.setCurrentCriterion(CriterionType.ENGINE_POWER);
        //moving onto next state
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        super.show();
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    @Override
    public void criterion() {
        super.criterion();
        HashMap <PlayerColor ,Integer> results = context.evaluateCriterion();
        EffectUpdater.setCriterionResult(results);
        if (currentPlayer.getChoiceNeeded()){ //TODO it has to be set in the player method (if the Criterion is improvable)
            context.setChoice(Choice.BATTERY_CHOICE);
            context.setCurrentContextType(ContextType.CHOICE);
        }
        else{
            context.setCurrentContextType(ContextType.REWARD);
        }
    }

    @Override
    public void choice() {
        //current player is satisfied; we can reward him AND he is not required to choose anymore!
        super.choice();
        currentPlayer.setChoiceNeeded(false);
        context.setCurrentContextType(ContextType.REWARD);
        effect();
    }

    @Override
    public void reward() {
        super.reward();
        //moves rocket of the current player forward and skip to the next player
        game.getFlightboard().moveForward(currentPlayer.getEnginePower(),currentPlayer.getRocket());
        count++; //time to process the next player (if necessary)
        context.setCurrentContextType(ContextType.SETUP);
        effect();
    }

    @Override
    public void end() {
        //1) check loss
        // no engine power OR he has been dubbed
        List<Player> lost = new ArrayList<>();
        for(Player player : game.getActive_players()){
            if(player.getEnginePower()==0 || player.isLapped(game.getActive_players().size())){
                lost.add(player);
            }
        }
        for (Player player : lost) {
            game.handleLoss(player.getRocket().getColor());
        }
        //2)Order activePlayers by looking at new current positions. Note that during the Card you don't want to modify that list since it's used to cycle in the setUp method!
        game.orderActivePlayers();
    }

    @Override
    public void attack() {
    }

    @Override
    public void penalty() {
    }
}

