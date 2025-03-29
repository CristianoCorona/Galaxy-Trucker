package it.polimi.ingsw.app.server.model.cards;

public abstract class Attackers extends Card{
    private final float cannonStrenght;

    public Attackers(String name, int level, int lostDays, int rewardCredits,int lostThings, float cannonStrenght) {
        super(name, level, lostDays, rewardCredits);
        this.cannonStrenght = cannonStrenght;
    }
    public float getCannonStrenght() {
        return cannonStrenght;
    }


}
