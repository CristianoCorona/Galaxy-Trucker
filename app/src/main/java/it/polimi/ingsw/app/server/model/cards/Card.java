package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public abstract class Card {

    final String name;
    final protected int level;
    final protected int lostDays;
    final protected int rewardCredits;
    final protected int lostThings;

    public Card(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        this.name = name;
        this.level = level;
        this.lostDays = lostDays;
        this.rewardCredits = rewardCredits;
        this.lostThings = lostThings; //what "things" is depends on the specific card
    }

    @Override
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                ", lostThings=" + lostThings +
                '}';
    }

    public abstract void effect(Game game);
}
