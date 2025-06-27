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
class AbandonedStationTest {

    private Game game = new IntermediateFlight();
    private Card station;
    private Player blue;
    private Player red;

    private static final Connector UNI = new UniversalPipe();
    private static final Connector SMOOTH = new SmoothSide();

    //Test initialization helper
    private void buildPlayDeck() {
        Context ctx = game.getContext();
        //dummy cards to fill scrydecks
        Card dummy = new OpenSpace(game, ctx, 1, 0, 0, 0, "dummy");
        ArrayList<Card> deck = new ArrayList<>();
        deck.add(dummy); deck.add(dummy); deck.add(dummy);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 0);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 1);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck), 2);
    }

    private void buildBlueShip() throws InvalidSpaceExc {
        //starting cabin already present at (2,3). Add humans to it later.
        //add a cargohold to receive goods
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

        game.setState(State.ASSEMBLING);
        game.getHourglass().start();
        game.placeRocket(PlayerColor.BLUE, 4);
        game.placeRocket(PlayerColor.RED,  1);
    }

    @Test
    void testSuccessfulLandingMovesRocketAndTriggersGoodsChoice() {
        //Creating the card: 1 crewmate required, 1 lostday
        List<GoodsType> goods = new ArrayList<>(List.of(GoodsType.BLUE));
        station = new AbandonedStation(game, game.getContext(), 1, 1, 0, 0, goods, "img");
        game.getContext().setCurrentCard(station);

        int initialPos = blue.getRocket().getPosition();

        //Starting effect: might be needed more than one go if first player doesnt meet requirements
        station.setUp();
        while (game.getContext().getCurrentContextType() == ContextType.SETUP) {
            station.setUp();
        }

        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
        assertEquals(Choice.CREW_CHOICE, game.getContext().getChoice());
        assertTrue(blue.getChoiceNeeded());

        //player decides to sacrifice one human from cabin (2,3)
        station.handleCrewChoice(game, blue, true, 0,0, 2,3, 1);

        //rocket backs up 1 place
        int expectedPos = (initialPos - 1 + 24) % 24;
        assertEquals(expectedPos, blue.getRocket().getPosition());

        //after penalty, goods choice
        assertEquals(Choice.GOODS_CHOICE, game.getContext().getChoice());
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());

        //checking if cabin lost a human
        Component cabinComp = blue.getShip().getFromGrid(2,3).orElseThrow();
        assertEquals(1, cabinComp.getPrimaryInfo());

        //player puts goods in cargohold
        station.handleGoodsChoice(game, blue, true,0,0, 2,4, 0);
        Component holdComp = blue.getShip().getFromGrid(2,4).orElseThrow();
        assertTrue(holdComp.getCargoArray().get(0).isPresent());
        assertTrue(game.getContext().getCurrentReward().isEmpty());
    }

    @Test
    void testCriterionSkipsPlayerIfNotEnoughCrew() {
        //card requires 3 crewmates, blue has 0
        List<GoodsType> goods = List.of(GoodsType.GREEN);
        station = new AbandonedStation(game, game.getContext(),1,1,0,3, goods, "img");
        game.getContext().setCurrentCard(station);

        station.setUp();
        //since blue doesnt have crewmates required, ContextType stays SETUP (goes to next player)
        assertEquals(ContextType.SETUP, game.getContext().getCurrentContextType());

        //should do nothing
        station.penalty();
        station.attack();
        station.show();
        station.reward();
        assertEquals(ContextType.SETUP, game.getContext().getCurrentContextType());
    }

    @Test
    void testRefusalToLandSkipsPlayer() {
        List<GoodsType> goods = new ArrayList<>(List.of(GoodsType.BLUE));
        station = new AbandonedStation(game, game.getContext(), 1, 1, 0, 0, goods, "img");
        game.getContext().setCurrentCard(station);

        station.setUp();
        while (game.getContext().getCurrentContextType() == ContextType.SETUP) {
            station.setUp();
        }

        //not invoking handleCrewChoice() but choice() simulates refusal
        station.choice();

        assertEquals(ContextType.END, game.getContext().getCurrentContextType());
        assertFalse(blue.getChoiceNeeded());
    }

    @Test
    void testHandleCrewChoiceWrongComponentThrows() {
        List<GoodsType> goods = new ArrayList<>(List.of(GoodsType.YELLOW));
        station = new AbandonedStation(game, game.getContext(), 1, 1, 0, 0, goods, "img");
        game.getContext().setCurrentCard(station);

        station.setUp();
        while (game.getContext().getCurrentContextType() == ContextType.SETUP) {
            station.setUp();
        }

        // invalid component
        assertThrows(InvalidComponentExc.class, () -> station.handleCrewChoice(game, blue, true, 0,0, 2,4, 1));
    }

    @Test
    void testHandleCrewChoiceNotEnoughCrewThrows() {
        List<GoodsType> goods = new ArrayList<>(List.of(GoodsType.GREEN));
        station = new AbandonedStation(game, game.getContext(), 1, 1, 0, 0, goods, "img");
        game.getContext().setCurrentCard(station);

        station.setUp();
        while (game.getContext().getCurrentContextType() == ContextType.SETUP) {
            station.setUp();
        }

        //Cabin has 2 humans, asking to remove 3 (not available)
        assertThrows(InvalidComponentExc.class, () -> station.handleCrewChoice(game, blue, true, 0,0, 2,3, 3));
    }
}