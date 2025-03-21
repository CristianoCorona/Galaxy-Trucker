package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class Smugglers extends Attackers {

    private final int penality;
    private final List<Good> goodsList;

    public Smugglers(String name, int level, int lostDays, int rewardCredits, float cannonStrenght, int penality, List<Good> goodsList) {
        super(name, level, lostDays, rewardCredits, cannonStrenght);
        this.penality = penality;
        this.goodsList = goodsList;

    }

    public void effect(Game game) {
        //for(ShipBoard shipBoard : game.getActivePlayers()){   non serve giusto?
            if(shipBoard.calculateCannonStrenght() > getCannonStrenght()){
                game.getFlightBoard().moveBackwards(shipBoard.getMyRocket(),getLostDays());
                shipBoard.addGood(goodsList);
                //break;
            } else if (shipBoard.calculateCannonStrenght() < getCannonStrenght()) {
                shipBoard.removeGood(penality);
            }

       // }

    }
}
