package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class CannonadePenalty extends Penalty{
    private final List <Cannon> cannonadeList

    public CannonadePenalty(List<Cannon> cannonadeList) {
        this.cannonadeValues = cannonadeValues;
    }

    @Override
    public void applyPenalty(Game game, ShipBoard target) {
        game.getFlightBoard().setIncomingCannonade(cannonadeList);
    }
}
