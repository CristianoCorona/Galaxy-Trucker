package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class AbandonedShipTest {
    private Game game;
    private Card shipCard;
    private Player blue;
    private Player red;

    private static final Connector UNI = new UniversalPipe();
    private static final Connector SMOOTH = new SmoothSide();

    private void buildPlayDeck() {
        Context ctx = game.getContext();
        Card dummy = new OpenSpace(game, ctx, 1, 0, 0, 0, "d");
        List<Card> deck = List.of(dummy, dummy, dummy);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 0);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 1);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 2);
    }

    private void buildBlueShip() throws InvalidSpaceExc {
        //Add a CargoHold so we also have a wrong component to pick
        CargoHold hold = new CargoHold(SMOOTH, UNI, SMOOTH, SMOOTH, 2);
        blue.getShip().weldComponent(hold, 2, 4);
    }

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED",  PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        buildBlueShip();
        buildPlayDeck();

        //place rockets
        game.setState(State.ASSEMBLING);
        game.getHourglass().start();
        game.placeRocket(PlayerColor.BLUE, 4);
        game.placeRocket(PlayerColor.RED,  1);
    }

    @Test
    void test_SuccessfulLandingGivesCreditsAndMovesBackward() {
        int lostDays = 2;
        int rewardCredits = 5;
        int crewRequired = 0;
        shipCard = new AbandonedShip(game, game.getContext(), 1, lostDays, rewardCredits, crewRequired, "img");
        game.getContext().setCurrentCard(shipCard);

        int initialPos = blue.getRocket().getPosition();
        int initialCredits = blue.getCredits();

        shipCard.setUp();
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
        //No crewmate to sacrifice (num==0)
        shipCard.handleCrewChoice(game, blue, true, 0,0, 2,3, 0);
        //Rocket goes back lostDays
        int expectedPos = (initialPos - lostDays + 24) % 24;
        assertEquals(expectedPos, blue.getRocket().getPosition());
        // Credits added
        assertEquals(initialCredits + rewardCredits, blue.getCredits());
        // Context in REWARD
        assertEquals(ContextType.REWARD, game.getContext().getCurrentContextType());

        Component cabinComp = blue.getShip().getFromGrid(2,3).orElseThrow();
        assertEquals(2, cabinComp.getPrimaryInfo());
    }

    @Test
    void test_CriterionSkipsIfNotEnoughCrew() {
        shipCard = new AbandonedShip(game, game.getContext(), 1, 1, 0, 3, "img");
        game.getContext().setCurrentCard(shipCard);

        shipCard.setUp();
        assertEquals(ContextType.SETUP, game.getContext().getCurrentContextType());
    }

    @Test
    void testHandleCrewChoiceWrongComponent() {
        shipCard = new AbandonedShip(game, game.getContext(), 1, 1, 0, 0, "img");
        game.getContext().setCurrentCard(shipCard);

        shipCard.setUp();
        assertThrows(InvalidComponentExc.class, () -> shipCard.handleCrewChoice(game, blue, true, 0,0, 2,4, 1)); // 2,4 è CargoHold
    }

    @Test
    void testHandleCrewChoiceTooManyCrew() {
        shipCard = new AbandonedShip(game, game.getContext(), 1, 1, 0, 0, "img");
        game.getContext().setCurrentCard(shipCard);

        shipCard.setUp();
        //Cabin has 0 humans, trying to remove 3
        assertThrows(InvalidComponentExc.class, () -> shipCard.handleCrewChoice(game, blue, true, 0,0, 2,3, 3));
    }

    @Test
    void testShouldNotDoAnything() {
        shipCard = new AbandonedShip(game, game.getContext(), 1, 0, 0, 0, "img");
        game.getContext().setCurrentCard(shipCard);

        shipCard.setUp();
        shipCard.show();
        shipCard.attack();
        shipCard.penalty();
        shipCard.reward(); //goes to END
        shipCard.end();
        assertEquals(ContextType.END, game.getContext().getCurrentContextType());
    }
}