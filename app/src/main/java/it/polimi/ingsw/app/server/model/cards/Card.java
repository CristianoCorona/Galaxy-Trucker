package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public abstract class Card {

    final protected String name;
    final protected int level;
    final protected int lostDays;
    final protected int rewardCredits;
    final protected int lostThings;
    final protected Context context;

    public Card(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        this.name = name;
        this.level = level;
        this.lostDays = lostDays;
        this.rewardCredits = rewardCredits;
        this.lostThings = lostThings;
        context = Context.SHOW;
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
    public abstract void handleDecision(PlayerColor color, boolean choice, int row, int col);

    public Context getContext() {
        return context;
    }
}
