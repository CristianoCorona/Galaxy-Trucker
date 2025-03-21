package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class OpenSpace extends Card {
    public OpenSpace(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public void effect(Game game){
        game.getFlightboard().setCurrCard(this); //todo
        for (Shipboard p: game.getActivePlayers()){ //todo
            p.computeEnginePower(); //todo
        }
        return;
    }
}
