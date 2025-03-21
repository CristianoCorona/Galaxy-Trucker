package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class MeteorSwarm extends Card {
    private final List<Meteor> incomingMeteors;

    public MeteorSwarm(String name, int level, int lostDays, int rewardCredits, int lostThings, List<Meteor> incomingMeteors) {
        super(name, level, lostDays, rewardCredits, lostThings);
        this.incomingMeteors = incomingMeteors;
    }

    @Override
    public void effect(Game game) {
        game.getFlightboard().setCurrCard(this); //todo
        game.getFlightboard().setIncomingMeteors(incomingMeteors); //todo
        return;
    }
}
