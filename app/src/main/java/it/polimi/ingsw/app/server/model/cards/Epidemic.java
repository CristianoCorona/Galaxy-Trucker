package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.exceptions.OutOfBoundsExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.*;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Epidemic extends Card {
    private final HashMap<Player, Set<Component>> affected = new HashMap<>();

    @JsonCreator
    public Epidemic(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
            ){
        super("Epidemic", game, context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) { //note: num might be automatically set to one by the view
        if(!affected.get(player).contains(player.getShip().getFromGrid(row_target,col_target))||num<=0||num>2){ //if it's not an affected Cabin or num is problematic
            throw new InvalidComponentExc("Input doesn't respect card rules");
        }
        context.solveChoice(player,choice,row_battery,col_battery,row_target,col_target,num);
        affected.get(player).remove(player.getShip().getFromGrid(row_target,col_target)); //cabin has been penalized
        if(affected.get(player).isEmpty()){ //player has disinfected every cabin
            player.setChoiceNeeded(false);
            List<Player> involvedPlayers = context.getPlayersInvolved();
            involvedPlayers.remove(player);
            context.setPlayersInvolved(involvedPlayers);
            affected.remove(player);
        }
        if(affected.isEmpty()){ //all players have disinfected their cabin
            context.setCurrentContextType(ContextType.END);
            effect();
        }
    }

    @Override
    public void setUp() {
        List<Player> involvedPlayers = new ArrayList<>();
        for(Player player : game.getActive_players()){
            if(isAffected(player)){
                involvedPlayers.add(player);
            }
        }
        context.setPlayersInvolved(involvedPlayers);
        context.setChoice(Choice.CREW_CHOICE);
        context.setCurrentContextType(ContextType.CHOICE);
    }

    private boolean isAffected(Player player){
        if(!player.getShip().getComponents_map().containsKey("Cabin")){ //player has no cabin
            return false;
        }
        affected.put(player,new HashSet<>());
        Component currNeigh;
        for (Component cabin : player.getShip().getComponents_map().get("Cabin")){
            for(Orientation orientation : Orientation.values()){
                try {
                    if(cabin.getNeighbor(player.getShip(),orientation).isPresent()) {
                        currNeigh=cabin.getNeighbor(player.getShip(),orientation).get();
                        if (currNeigh.getComponentCode().equals("Cabin") && cabin.getPrimaryInfo() != 0) { //if I have neigh cabins and there's at least one crew mate to remove
                            affected.get(player).add(cabin);
                        }
                    }
                }
                catch (OutOfBoundsExc e){} // no problem for our Criterion
            }
        }
        return !affected.get(player).isEmpty();
    }

    @Override
    public void end() {
        for(Player p : game.getActive_players()){
            if(p.computeCriterion(CriterionType.CREW_NUMBER)==0){
                game.handleLoss(p.getRocket().getColor());
            }
        }
        context.reset();
        //todo: game-logic to change state
    }

    @Override
    public void show() {
    }

    @Override
    public void criterion() {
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
