package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

import java.util.List;

public class CombatZone extends Card{
    private final List<Criterion> criterion;

    public CombatZone(String name, int level, int lostDays, int rewardCredits,List<Criterion> criterion) {
        super(name, level, lostDays, rewardCredits);
        this.criterion = criterion;
    }

    public void effect(Game game){
        for(Criterion criterion : criterion){
            ShipBoard target=criterion.evaluateCriterion(game);
            criterion.getPenalty().applyPenalty(game,target);
        }


    }






}
