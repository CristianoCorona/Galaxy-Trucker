package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class AbandonedShip extends Card{
    public AbandonedShip(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                ", lostCrewmates=" + lostThings +
                '}';
    }

    @Override
    public void effect(Game game) {
        game.getFlightboard().setCurrCard(this); //todo
        return;
    }
}
