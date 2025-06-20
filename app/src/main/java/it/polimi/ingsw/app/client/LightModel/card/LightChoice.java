package it.polimi.ingsw.app.client.LightModel.card;

import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.model.cards.Planet;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public enum LightChoice {
    BATTERY_CHOICE{
    },
    CREW_CHOICE{},
    GOODS_CHOICE{
    },
    LANDINGPLANET_CHOICE{
    },
    YESORNO_CHOICE{
    },
    NO_CHOICE{
    };
}
