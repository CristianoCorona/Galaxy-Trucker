package it.polimi.ingsw.app.client.LightModel.card;

import it.polimi.ingsw.app.server.model.cards.Choice;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.ContextType;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.HashMap;
import java.util.List;

public enum LightPenaltyType {
    FLIGHT_DAYS("Flight Days"){

    },
    CREW_LOSS("Crew Loss"){

    },
    GOOD_LOSS("Goods Loss"){
    },
    HIT("Hit") {

    },
    NO_PENALTY("No penalty"){
    };

    private final String name;

    LightPenaltyType(String name) { this.name=name;}

    public String getName() {
        return name;
    }
}
