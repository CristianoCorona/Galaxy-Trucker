package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Stardust extends Card{
    private int count;
    private Player currentPlayer;
    private int currentPenalty;

    @JsonCreator
    public Stardust(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
            ){
        super("Stardust", game, context, level, lostDays, rewardCredits, lostThings, image);
        count=0;
        currentPlayer=null;
        currentPenalty=0;
    }

    @Override
    public void setUp() {
        ArrayList<Player> players = new ArrayList<>(game.getActive_players());
        Collections.reverse(players);
        try{
            currentPlayer=game.getActive_players().get(count);
        }
        catch (IndexOutOfBoundsException e){ //active players are finished
            context.setCurrentContextType(ContextType.END);
            effect();
            return;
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
        context.setCurrentPenalty(new Penalty(game,currentPenalty,null,PenaltyType.FLIGHT_DAYS,null));
        context.applyPenalty();
        count++;
        context.setCurrentContextType(ContextType.SETUP);
    }

    @Override
    public void end() {
        for (Player player: game.getActive_players()){
            if(player.isLapped(game.getActive_players().size())){ game.handleLoss(player.getRocket().getColor()); }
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
