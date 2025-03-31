package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.stream.Collectors;

public class Stardust extends Card{

    private int count;
    private Player currentPlayer;
    private int currentPenalty;

    public Stardust(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
        count=0;
        currentPlayer=null;
        currentPenalty=0;
    }

    @Override
    public void handleDecision(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target) {

    }

    @Override
    public void setUp() {
        ArrayList<Player> players = new ArrayList<>(game.getActivePlayers());
        Collections.reverse(players);
        try{
            currentPlayer=game.getActivePlayers(count);
        }
        catch (IndexOutOfBoundsException e){ //active players are finished
            context.setCurrentContextType(ContextType.END);
            effect();
        }
        ArrayList<Player> playersInvolved = new ArrayList<>();
        playersInvolved.add(currentPlayer);
        context.setPlayersInvolved(playersInvolved);
        context.setCurrentCriterion(CriterionType.EXPOSED_CONNECTORS);
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    @Override
    public void criterion() {
        currentPenalty = currentPlayer.getShip().countExposedConnectors();
        context.setCurrentContextType(ContextType.PENALTY);
        effect();
    }

    @Override
    public void penalty() {
        context.setCurrentPenalty(PenaltyType.FLIGHT_DAYS);
        game.getFlightboard().moveBackward(currentPlayer.getRocket(),currentPenalty);
        count++;
        context.setCurrentContextType(ContextType.SETUP);
    }

    @Override
    public void end() {
        for (Player player: game.getActivePlayers()){
            if(player.isDubbed()){ game.endFlight(player);}
        }
        game.orderActivePlayers();
        context.reset();
        //todo: logic for game-state system
    }

    @Override
    public void attack() {
    }

    @Override
    public void choice() {
    }

    @Override
    public void reward() {
    }
}
