package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public abstract class Penalty {
    public abstract void applyPenalty(Game game, ShipBoard target);
}
