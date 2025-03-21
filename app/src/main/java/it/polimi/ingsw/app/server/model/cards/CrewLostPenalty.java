package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class CrewLostPenalty extends Penalty{
    private final int crewLost;

    public CrewLostPenalty(int crewLost) {
        this.crewLost = crewLost;
    }


    @Override
    public void applyPenalty(Game game, ShipBoard target) {
        target.removeCrew(crewLost);
    }
}
