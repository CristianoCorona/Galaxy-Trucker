package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public abstract class Card {

    final private String name;
    final private int level;
    final private int lostDays;
    final private int rewardCredits;

    public Card(String name, int level, int lostDays, int rewardCredits) {
        this.name = name;
        this.level = level;
        this.lostDays = lostDays;
        this.rewardCredits = rewardCredits;
    }

    @Override
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                '}';
    }

    public abstract void effect(Game game);
}
