package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class Slavers extends Attackers{
    private final int numCrewmateLost;

    public Slavers(String name, int level, int lostDays, int rewardCredits, float cannonStrenght, int numCrewmateLost) {
        super(name, level, lostDays, rewardCredits, cannonStrenght);
        this.numCrewmateLost = numCrewmateLost;
    }

    public void effect(Game game) {
        //for(ShipBoard shipBoard : game.getActivePlayers()){ /non serve giusto?
            if(shipBoard.calculateCannonStrenght() > getCannonStrenght()){
                int cred=shipBoard.getCredits();
                shipBoard.setCredits(cred+getRewardCredits());
                game.getFlightBoard().moveBackwards(shipBoard.getMyRocket(),getLostDays());
                //break;
            } else if (shipBoard.calculateCannonStrenght() < getCannonStrenght()) {
                shipBoard.removeCrewmateLost(numCrewmateLost);
            }

    }
}
