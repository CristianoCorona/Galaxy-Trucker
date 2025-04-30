package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JacksonInject;

public class Planets extends Card{
    final private List<Planet> planets;

    @JsonCreator
    public Planets(
            @JsonProperty("name") String name, 
            @JacksonInject Game game, 
            @JacksonInject Context context, 
            @JsonProperty("level") int level, 
            @JsonProperty("lostDays") int lostDays, 
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings, 
            @JsonProperty("planets") List<Planet> planets
            ){
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
        this.planets = planets;
    }

    @Override
    public void effect(Game game) {
        game.getFlightboard().setCurrCard(this); //todo
        game.getFlightboard().setAvailablePlanets(planets); //todo
        return;
    }
}
