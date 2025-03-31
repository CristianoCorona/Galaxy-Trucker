package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.Optional;

import it.polimi.ingsw.app.server.model.cards.*;

public class Sabotage extends Card{

    private int rolls = 0;
    private Player looser=null;

    public Sabotage(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public void setUp() {
        context.setCurrentCriterion(CriterionType.CREW_NUMBER);
        ArrayList<Player> playersInvolved = new ArrayList<>();
        looser = game.getActivePlayers().stream()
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
        context.setCurrentPenalty(PenaltyType.HIT);
        context.setIncomingHit(new Hit(null, HitType.SABOTAGE));
        context.setCurrentContextType(ContextType.ATTACK);
        effect();
    }

    @Override
    public void attack() {
        while(rolls<3) {
            int row_result = looser.rollDices();
            int col_result = looser.rollDices();
            Optional<Component> target = looser.getShip().getFrromGrid(row_result,col_result);
            if(target.isEmpty) { //hit missed
                context.setCurrentContextType(ContextType.SHOW);
                rolls++;
                return;
            }
            else{ //target has to be destroyed
                looser.getShip().destroyComponent(row_result,col_result);
                //todo->state shift to validation + return in END (incrementing count,...)
            }

        }
        //player has survived 3 rolls; he is safe now!
        context.setCurrentContextType(ContextType.END);
    }

    @Override
    public void end() {
        if(context.getPlayersInvolved().getFirst().computeCriterion(CriterionType.CREW_NUMBER)==0){game.endFlight(looser);}
        context.reset();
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
    public void handleDecision(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target) {}
}
