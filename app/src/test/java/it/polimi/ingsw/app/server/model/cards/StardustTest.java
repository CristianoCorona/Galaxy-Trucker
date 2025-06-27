package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class StardustTest {

    private IntermediateFlight game;
    private Stardust stardust;
    private Player blue;
    private Player red;

    private static final Connector UNI = new UniversalPipe();
    private static final Connector SMOOTH = new SmoothSide();

    private void buildPlayDeck() {
        Context ctx = game.getContext();
        //dummy cards to fill playdeck in order to run
        Card c1 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c2 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c3 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c4 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c5 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c6 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c7 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c8 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");
        Card c9 = new OpenSpace(game, ctx, 2, 0, 0, 0, "dummy");

        ArrayList<Card> deck1 = new ArrayList<>();
        deck1.add(c1); deck1.add(c2); deck1.add(c3);
        ArrayList<Card> deck2 = new ArrayList<>();
        deck2.add(c4); deck2.add(c5); deck2.add(c6);
        ArrayList<Card> deck3 = new ArrayList<>();
        deck3.add(c7); deck3.add(c8); deck3.add(c9);

        game.getFlightboard().setScryDeck(deck1, 0);
        game.getFlightboard().setScryDeck(deck2, 1);
        game.getFlightboard().setScryDeck(deck3, 2);
    }

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();

        // Adding players
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED", PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        buildBlueShip();
        buildPlayDeck();
        game.setState(State.ASSEMBLING);
        game.getHourglass().start();

        game.placeRocket(PlayerColor.BLUE, 1);
        game.placeRocket(PlayerColor.RED,  4);

        // Prepare Stardust card and context
        Context ctx = game.getContext();
        stardust = new Stardust(game, ctx, 2, 0, 0, 0, "test");
        ctx.setCurrentCard(stardust);
        // Switch to resolving-card phase
        game.setState(State.RESOLVING_CARD);
    }

    private void buildBlueShip() throws InvalidSpaceExc {
        Component engine = new Engine(UNI, SMOOTH, SMOOTH, SMOOTH); // orientation NORTH by default
        // Starting cabin is at (2,3); place engine right below it
        blue.getShip().weldComponent(engine, 3, 3);
    }

    @Test
    void testPenaltyMovesRocketBackwardCorrectly() {
        int initialPosBlue = blue.getRocket().getPosition();
        int trackSize = game.getFlightboard().getBoard_track().size();
        int expectedPenaltyBlue = blue.getShip().countExposedConnectors(); // 3 in this setup

        stardust.setUp();
        stardust.show();   // triggers criterion internally
        stardust.criterion();
        stardust.penalty(); // applies penalty to BLUE and prepares next player

        int expectedPosBlue = Math.floorMod(initialPosBlue - expectedPenaltyBlue, trackSize);
        assertEquals(expectedPosBlue, blue.getRocket().getPosition(), "Blue rocket should move backward by the number of exposed connectors");
    }

    @Test
    void testEndRemovesLappedPlayers() {
        // Force BLUE to be lapped (position index 3 means 3rd place, > number of players (2))
        blue.setPosition(3);
        // Ensure Red stays within bounds
        red.setPosition(1);

        stardust.end();

        assertFalse(game.getActive_players().contains(blue), "Lapped player should be removed from active players at card end phase");
        assertTrue(game.getActive_players().contains(red));
        //should do nothing
        stardust.reward();
        stardust.choice();
        stardust.attack();
    }
}