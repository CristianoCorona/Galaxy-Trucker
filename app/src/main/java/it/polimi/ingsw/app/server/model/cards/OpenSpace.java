package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class OpenSpace extends Card {

    private int count;
    private Player currentPlayer;
    private final HashSet<Component> usedDoubleEngines;

    public OpenSpace(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, game,context, level, lostDays, rewardCredits, lostThings);
        count=0; //I start from the first player; active players needs to be ordered when we start card resolution
        currentPlayer = null;
        usedDoubleEngines=new HashSet<>();
    }

    @Override
    public void handleDecision(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target) {
        try{
            game.getPlayerByColor(color).improveCriterion(row_battery,col_battery); //todo: discuss with Player section;
            usedDoubleEngines.add(currentPlayer.getShip().getFromGrid(row_target,col_target));
            if(usedDoubleEngines.equals(currentPlayer.getShip().getComponentsMap().get("DoubleEngine"))||currentPlayer.getBatteries()==0)
                currentPlayer.setChoiceNeeded(false); //If he already used all of its doubleEngines or he has no more batteries
        }
        catch(){}; //todo:depends on thrown exception
    }

    @Override
    public void setUp() {
        //setting players
        try{
            currentPlayer = game.getActivePlayers().get(count); //starting from the first player
        }
        catch (IndexOutOfBoundsException e){ //active players are finished
            context.setCurrentContextType(ContextType.END);
            effect();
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
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    @Override
    public void criterion() {
        HashMap<Player,Integer> results = context.evaluateCriterion();
        if (currentPlayer.getChoiceNeeded()){
            context.setCurrentContextType(ContextType.CHOICE);
        }
        else{
            context.setCurrentContextType(ContextType.REWARD);
            effect();
        }
    }

    @Override
    public void choice() {
        //current player is satisfied; we can reward him AND he is not required to choose anymore!
        currentPlayer.setChoiceNeeded(false);
        context.setCurrentContextType(ContextType.REWARD);
        effect();
    }

    @Override
    public void reward() {
        //moves rocket of the current player forward and skip to the next player
        game.getFlightboard().moveForward(currentPlayer.getRocket(),currentPlayer.getEnginePower());
        count++; //time to process the next player (if necessary)
        context.setCurrentContextType(ContextType.SETUP);
        effect();
    }

    @Override
    public void end() {
        //1) check loss
        // no engine power OR he has been dubbed
        for(Player player : game.getActivePlayers()){
            if(player.getEnginePower()==0 || player.isDubbed()){ game.endFlight(player);}
        }
        //2)Order activePlayers by looking at new current positions. Note that during the Card you don't want to modify that list since it's used to cycle in the setUp method!
        game.orderActivePlayers();
        //3) Clean up context
        context.reset();
        //todo: logic for game-state system
    }

    @Override
    public void attack() {
    }

    @Override
    public void penalty() {
    }
}

