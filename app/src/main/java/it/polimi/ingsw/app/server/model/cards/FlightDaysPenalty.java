package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class FlightDaysPenalty extends Penalty {
    private final int days;
    public FlightDaysPenalty(int days) {
        this.days = days;
    }


    @Override
    public void applyPenalty(Game game, ShipBoard target) {
        game.getFlightBoard().moveBackwards(target.getMyRocket(),days);
    }
}
