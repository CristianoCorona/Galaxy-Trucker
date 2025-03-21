package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

import java.util.List;

public class Planets extends Card{
    final private List<Planet> planets;

    public Planets(String name, int level, int lostDays, int rewardCredits,int lostThings, List<Planet> planets) {
        super(name, level, lostDays, rewardCredits, lostThings);
        this.planets = planets;
    }

    @Override
    public void effect(Game game) {
        game.getFlightboard().setCurrCard(this); //todo
        game.getFlightboard().setAvailablePlanets(planets); //todo
        return;
    }
}
