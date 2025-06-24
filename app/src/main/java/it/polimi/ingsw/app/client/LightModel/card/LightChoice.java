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
        @Override
        public void displayChoice(LightCard card) { card.displayBatteryChoice();}

        @Override
        public void handle(LightCard card, String input) { card.handleBatteryChoice(input);}
    },
    CREW_CHOICE{
        @Override
        public void displayChoice(LightCard card) { card.displayCrewChoice();}

        @Override
        public void handle(LightCard card, String input) { card.handleCrewChoice(input);}
    },
    GOODS_CHOICE{
        @Override
        public void displayChoice(LightCard card) {  card.displayGoodsChoice();}
        @Override
        public void handle(LightCard card, String input) { card.handleGoodsChoice(input);}
    },
    LANDINGPLANET_CHOICE{
        @Override
        public void displayChoice(LightCard card) { card.displayLandingPlanetChoice();}
        @Override
        public void handle(LightCard card, String input) { card.handleLandingPlanetChoice(input);}
    },
    YESORNO_CHOICE{
        @Override
        public void displayChoice(LightCard card) { card.displayYesOrNoChoice();}
        @Override
        public void handle(LightCard card, String input) { card.handleYesOrNoChoice(input);}
    },
    NO_CHOICE{
        @Override
        public void displayChoice(LightCard card) { throw new RuntimeException("No choice required");}
        @Override
        public void handle(LightCard card, String input) { throw new RuntimeException("No choice required");}
    };

    public abstract void displayChoice(LightCard card);
    public abstract void handle(LightCard card, String input);
}
