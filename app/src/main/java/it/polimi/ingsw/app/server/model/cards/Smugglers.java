package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.exceptions.OutOfBoundsExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Smugglers extends Card {
    private final List<GoodsType> goods;
    private final int strength;
    private int count=0;
    private int currPlayerPower=0;
    private final List<Component> usedDoubleCannons=new ArrayList<>();
    private Player currentPlayer=null;

    @JsonCreator
    public Smugglers(
            //@JsonProperty("name") String name,
            @JacksonInject Game game, 
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int lostThings, 
            @JsonProperty("goods") List<GoodsType> goods, 
            @JsonProperty("strength") int strength,
            @JsonProperty("image") String image
            ){
        super("Smugglers", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.goods = goods;
        this.strength = strength;
    }

    @Override
    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        Optional<Component> currentDoubleCannon;
        //player must get something within the grid
        currentDoubleCannon = player.getShip().getFromGrid(row_target,col_target);
        //Exceptions
        if (currentDoubleCannon.isEmpty()) throw new EmptyExc();

        if(!currentDoubleCannon.get().getComponentCode().equals("DoubleCannon")){ //the player is trying to boost is power with a wrong component
            throw new InvalidComponentExc("Not a DoubleCannon");
        }

        if(usedDoubleCannons.contains(currentDoubleCannon.get())) throw new InvalidComponentExc("This DoubleCannon has already been used");
        //
        Choice.BATTERY_CHOICE.handle(game,player,choice,row_battery,col_battery,row_target,col_target,num); //use battery
        currPlayerPower+=currentDoubleCannon.get().getPrimaryInfo();
        usedDoubleCannons.add(currentDoubleCannon.get());
        if(!Choice.BATTERY_CHOICE.canStillDecide(player, usedDoubleCannons)){ //if player cannot improve his strength anymore
            context.setCurrentContextType(ContextType.CRITERION);
            player.setChoiceNeeded(false);
            effect();
            return;
        }
    }

    @Override
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(choice){ //player wants the prize
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            context.setChoice(Choice.GOODS_CHOICE);
            context.setCurrentContextType(ContextType.CHOICE);
            return;
        }
        else{ //player doesn't want the reward; the card is solved
            player.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.END);
            effect();
        }
    }

    @Override
    public void handleGoodsChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        context.solveChoice(player,choice,row_battery,col_battery,row_target,col_target,num);
    }

    @Override
    public void setUp() {
        try {
            currentPlayer = game.getActive_players().get(count); //starting from the first player
        }
        catch (IndexOutOfBoundsException e){ //every player has been defeated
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
        context.setCurrentReward(goods);
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {
        HashMap<PlayerColor,Integer> results;
        results=context.evaluateCriterion();
        currPlayerPower=results.get(currentPlayer.getRocket().getColor());
        if(currentPlayer.getChoiceNeeded()){
            context.setChoice(Choice.BATTERY_CHOICE);
            context.setCurrentContextType(ContextType.CHOICE);
        }
    }

    @Override
    public void choice() { //player is satisfied with his strength
        context.setCurrentContextType(ContextType.CRITERION);
        effect();
    }

    @Override
    public void criterion() {
        if(currPlayerPower<strength){ //player loses
            context.setCurrentContextType(ContextType.PENALTY);
        }
        else if(currPlayerPower==strength){ //player ties:he is safe, but smugglers attack the next player
            count++;
            resetInternalState();
            context.setCurrentContextType(ContextType.SETUP);
            effect();
        }
        else{ //player wins!
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE); //does the player want to claim the reward?
        }
    }

    @Override
    public void penalty() {
        //the player looses his two most valuable goods (batteries if he has no goods, nothing if he is nullatenente): issue #24
        count++;
        resetInternalState();
        context.setCurrentContextType(ContextType.SETUP);
    }

    @Override
    public void reward() { //player is satisfied with his goods selection
        context.setCurrentContextType(ContextType.END);
        effect();
    }

    @Override
    public void end() {
        for(Player p: game.getActive_players()){
            for (Player player : game.getActive_players()){
                if(player.isLapped(game.getActive_players().size())){
                    game.handleLoss(player.getRocket().getColor());
                }
            }
            context.reset();
        }
    }

    public void resetInternalState(){
        currPlayerPower=0;
        usedDoubleCannons.clear();
        currentPlayer=null;
    }

    @Override
    public void attack() {
    }
}
