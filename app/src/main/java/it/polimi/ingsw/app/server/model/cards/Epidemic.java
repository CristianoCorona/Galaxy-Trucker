package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class Epidemic extends Card {

    public Epidemic(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public void effect(Game game) {
        for (Shipboard s: game.getActivePlayers()){ //todo forse da parallelizzare
            s.handleEpidemic();
        }
        return;
    }
}
