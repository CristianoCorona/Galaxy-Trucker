package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.InvalidStateExc;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;


public class AbandonedStation extends Card {
    //note that crewRequired is just another day for lostThings; it's always an int, but there's no loss in this card
    private final List <GoodsType> goods;
    private int count = 0;
    private boolean anybodyLanded = false;
    private int currPlayerLostCrew=0;
    private Player currPlayer=null;

    @JsonCreator
    public AbandonedStation(
            @JacksonInject Game game,
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits, 
            @JsonProperty("lostThings") int crewRequired,
            @JsonProperty("goods") List <GoodsType> goods,
            @JsonProperty("image") String image
            ){
        super("AbandonedStation", game, context, level, lostDays, rewardCredits, crewRequired, image);
        this.goods = goods;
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
            game.getFlightboard().moveBackward(lostDays,player.getRocket());
            player.setChoiceNeeded(false);
            super.reward();
            context.setChoice(Choice.GOODS_CHOICE);
        }
    }

    @Override
    public void handleGoodsChoice (Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        context.solveChoice(player,choice,row_battery,col_battery,row_target,col_target,num);
    }


    @Override
    public void setUp() {
        try {
            List<Player> involvedPlayers = new ArrayList<>();
            currPlayer = game.getActive_players().get(count++);
            involvedPlayers.add(currPlayer);
            context.setPlayersInvolved(involvedPlayers); //players have to choose if they want to land
            context.setCurrentReward(goods);
            context.setCurrentCriterion(CriterionType.CREW_NUMBER);
            context.setCurrentContextType(ContextType.CRITERION);
            effect();
        }
        catch(IndexOutOfBoundsException e){
            context.setCurrentContextType(ContextType.END);//nobody landed
            effect();
            return;
        }
    }

    @Override
    public void criterion() {
        int numCrewmates = currPlayer.computeCriterion(CriterionType.CREW_NUMBER);
        if(numCrewmates>=lostThings &&  (currPlayer.getShip().getComponents_map().containsKey("CargoHold")||currPlayer.getShip().getComponents_map().containsKey("SpecialCargoHold"))){ //player might land
            currPlayer.setChoiceNeeded(true);
            context.setChoice(Choice.CREW_CHOICE);
            context.setCurrentContextType(ContextType.CHOICE);
        }
        else {
            context.setCurrentContextType(ContextType.SETUP);
        }
    }

    @Override
    public void choice() {
        currPlayer.setChoiceNeeded(false);
        //player is satisfied: penalize and ending
        if(context.getChoice().equals(Choice.CREW_CHOICE)){
            context.setCurrentContextType(ContextType.SETUP); //player refused to land -> next player
        }
        else if( context.getChoice().equals(Choice.GOODS_CHOICE)){
            context.setCurrentContextType(ContextType.END);
        }
        else {
            throw new InvalidStateExc("Invalid choice for this card");
        }
        effect();
    }

    @Override
    public void reward() {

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
