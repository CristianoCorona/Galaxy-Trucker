package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public abstract class Criterion {

    private final CriterionType criterionType;
    private final Penalty penalty;

    public Criterion(CriterionType criterionType, Penalty penalty) {
        this.criterionType = criterionType;
        this.penalty = penalty;
    }

    public CriterionType getCriterionType() {
        return criterionType;
    }
    public Penalty getPenalty(){
        return penalty;
    }
    public abstract ShipBoard evaluateCriterion(Game game);


}
