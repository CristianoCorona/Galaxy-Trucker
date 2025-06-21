package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.game.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;

public class Planets extends Card {
    final private List<Planet> planets;
    private Player currPlayer = null;
    private int count = 0;
    private List<Player> landedPlayers = new ArrayList<>();

    @JsonCreator
    public Planets(
            @JacksonInject Game game,
            @JacksonInject Context context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("planets") List<Planet> planets,
            @JsonProperty("image") String image
    ){

        super("Planets", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.planets = planets;
    }


    @Override
    public void handleLandingPlanetChoice (Game game, Player player,boolean choice, int row_battery,
                                           int col_battery, int row_target, int col_target, int num){
        if (choice && num >= 0 && num < planets.size()) {
            Planet target = planets.get(num);
            if (target.getPlayer().isEmpty()) {
                target.setPlayer(player);
                landedPlayers.add(player);
                context.setCurrentReward(target.getGoods());        //if landed->get rewards
            }
        }
        player.setChoiceNeeded(false);
        count++;
        context.setCurrentContextType(ContextType.SETUP);
        effect();
    }

    @Override
    public void handleGoodsChoice (Game game, Player player,boolean choice, int row_battery,
                                   int col_battery, int row_target, int col_target, int num){
        context.solveChoice(player, choice, row_battery, col_battery, row_target, col_target, num);
    }


    @Override
    public void setUp () {
        try {
            List<Player> involvedPlayers = new ArrayList<>();
            currPlayer = game.getActive_players().get(count);
            involvedPlayers.add(currPlayer);
            context.setPlayersInvolved(involvedPlayers);
            context.setCurrentContextType(ContextType.SHOW);
            effect();
        } catch (IndexOutOfBoundsException e) {
            context.setCurrentContextType(ContextType.PENALTY);
            effect();
        }
    }

    @Override
    public void show () {
        context.setCurrentContextType(ContextType.CHOICE);
        context.setChoice(Choice.LANDINGPLANET_CHOICE);
    }

    @Override
    public void criterion () {
    }

    @Override
    public void attack () {
    }

    @Override
    public void choice () {
    }

    @Override
    public void penalty () {
        Collections.reverse(landedPlayers);
        context.setPlayersInvolved(landedPlayers);
        context.setCurrentPenalty(new Penalty(game, lostDays, null, PenaltyType.FLIGHT_DAYS,null));
        context.applyPenalty();
        context.setCurrentContextType(ContextType.END);
    }

    @Override
    public void reward () {
    }

    @Override
    public void end () {
        for (Player player : game.getActive_players()) {
            if (player.isLapped(game.getActive_players().size())) {
                game.handleLoss(player.getRocket().getColor());
            }
        }
        game.orderActivePlayers();
        context.reset();
    }
}
