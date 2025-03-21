package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class CannonStrength extends Criterion {

    public CannonStrength(CriterionType criterionType, Penalty penalty) {
        super(criterionType, penalty);
    }

    public ShipBoard evaluateCriterion(Game game){
        List <ShipBoard> shipBoardList = game.getActivePlayers();
        ShipBoard pen= shipBoardList.get(0);        //?????
        for(ShipBoard shipBoard : shipBoardList){
            if(shipBoard.calculateCannonStrenght()<pen.calculateCannonStrenght())
                pen=shipBoard;
        }
        return pen;
    }
}
