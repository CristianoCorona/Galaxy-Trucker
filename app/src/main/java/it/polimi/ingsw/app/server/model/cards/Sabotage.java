package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.cards.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;


public class Sabotage extends Card{ //after quite some time spent realizing this card, I noticed it wasn't present in the resources
    private int rolls = 0;
    private Player looser=null;

    @JsonCreator
    public Sabotage(
           @JacksonInject Game game,
           @JacksonInject Context context, 
           @JsonProperty("level") int level, 
           @JsonProperty("lostDays") int lostDays, 
           @JsonProperty("rewardCredits") int rewardCredits, 
           @JsonProperty("lostThings") int lostThings,
           @JsonProperty("image") String image
            ){
        super("Sabotage", game, context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void setUp() {
        super.criterion();
        context.setCurrentCriterion(CriterionType.CREW_NUMBER);
        ArrayList<Player> playersInvolved = new ArrayList<>();
        looser = game.getActive_players().stream()
                                        .min((p1,p2)->{ //sort by number of crewmates
                                            int crew1=p1.computeCriterion(CriterionType.CREW_NUMBER);
                                            int crew2=p2.computeCriterion(CriterionType.CREW_NUMBER);
                                            if(crew1>crew2) return 1;
                                            if(crew1<crew2) return -1;
                                            else { //if there's a tie
                                                if(p1.getPosition()>p2.getPosition()) return 1; //sort by position (from last to first)
                                                if(p1.getPosition()<p2.getPosition()) return -1;
                                                else return 0; //it shouldn't happen
                                            }
                                        })
                                        .get();
        playersInvolved.add(looser); //he will be penalized
        context.setPlayersInvolved(playersInvolved);
        context.setCurrentContextType(ContextType.SHOW);
    }

    @Override
    public void show() {//user wants to roll dices
        context.setCurrentContextType(ContextType.ATTACK);
        effect();
    }

    @Override
    public void attack() {
        while(rolls<3) {
            super.attack();
            int row_result = looser.rollDices();
            int col_result = looser.rollDices();
            Optional<Component> target = looser.getShip().getFromGrid(row_result,col_result);
            if(target.isEmpty()) { //hit missed
                context.setCurrentContextType(ContextType.SHOW);
                rolls++;
                return;
            }
            else{ //target has to be destroyed
                super.penalty();
                HashMap<PlayerColor,Component> targetMap = new HashMap<>();
                targetMap.put(looser.getRocket().getColor(), target.get());
                context.setCurrentContextType(ContextType.END); //effect() will be called from game.destroyComponent()
                PenaltyType.HIT.apply(game,context.getPlayersInvolved(),targetMap);
                return;
            }

        }
        //player has survived 3 rolls; he is safe now!
        context.setCurrentContextType(ContextType.END);
        effect();
    }

    @Override
    public void end() {
        super.end();
        if(context.getPlayersInvolved().getFirst().computeCriterion(CriterionType.CREW_NUMBER)==0){
            game.handleLoss(looser.getRocket().getColor());
        }
        game.getCurr_state().advanceAndStart(game);
    }
    @Override
    public void criterion() {}
    @Override
    public void choice() {}
    @Override
    public void penalty() {}
    @Override
    public void reward() {}
    @Override
    public void handleChoice(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {}
}
