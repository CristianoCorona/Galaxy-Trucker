package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class Pirate extends Attackers{
    private final List <Cannon> cannonList;

    public Pirate(String name, int level, int lostDays, int rewardCredits, float cannonStrenght, List<Cannon> cannonList) {
        super(name, level, lostDays, rewardCredits, cannonStrenght);
        this.cannonList = cannonList;
    }
    public void effect(Game game) {
        //for(ShipBoard shipBoard : game.getActivePlayers()){  non serve giusto?
            if(shipBoard.calculateCannonStrenght() > getCannonStrenght()){
                int cred=shipBoard.getCredits();
                shipBoard.setCredits(cred+getRewardCredits());
                game.getFlightBoard().moveBackwards(shipBoard.getMyRocket(),getLostDays());
               // break;
            } else if (shipBoard.calculateCannonStrenght() < getCannonStrenght()) {
                game.getFlightboard().setIncomingCannon(cannonList);
            }

    }
}
