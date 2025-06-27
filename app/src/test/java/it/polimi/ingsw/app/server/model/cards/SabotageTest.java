package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class SabotageTest {
    private Game game;
    private Player blue;
    private Player red;
    private Sabotage card;

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED", PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        Ship shipBlue = blue.getShip();
        Ship shipRed = red.getShip();
        // Equip starting cabins: RED 2 humans, BLUE 0 to make BLUE the looser
        Component blueCab = shipBlue.getFromGrid(2,3).get();
        assertEquals(0, blueCab.getPrimaryInfo());
        // cabin already has 0 by default
        Component redCab = shipRed.getFromGrid(2,3).get();
        redCab.setPrimaryInfo(Type.HUMAN.ordinal());

        // Place rockets
        game.getFlightboard().placeRocket(1, blue.getRocket());
        game.getFlightboard().placeRocket(2, red.getRocket());

        game.setState(State.FLIGHT);

        card = new Sabotage(game, game.getContext(),1,0,0,0,"img");
        game.getContext().setCurrentCard(card);
    }

    @Test
    void testSetUpSelectsPlayerWithFewestCrew() {
        card.setUp();
        assertTrue(game.getContext().getPlayersInvolved().contains(blue));
        assertFalse(game.getContext().getPlayersInvolved().contains(red));
    }

    @Test
    void testEndRemovesPlayerWithoutCrew() {
        card.setUp();
        int before = game.getActive_players().size();
        card.end();
        assertEquals(before-1, game.getActive_players().size());
        assertFalse(game.getActive_players().contains(blue));
        //should do nothing
        card.handleChoice(PlayerColor.BLUE, true, 2,5, 3, 4, 1);
        card.reward();
        card.penalty();
        card.criterion();
        card.choice();
    }
}