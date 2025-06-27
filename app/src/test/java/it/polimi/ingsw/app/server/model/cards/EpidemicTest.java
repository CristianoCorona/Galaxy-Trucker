package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class EpidemicTest {
    private Game game;
    private Player blue;
    private Player red;
    private Epidemic card;

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED", PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        // Equip starting cabins with humans
        Component startCab = blue.getShip().getFromGrid(2,3).get();
        startCab.setPrimaryInfo(Type.HUMAN.ordinal());

        // Add an adjacent cabin to BLUE with humans so that it is "affected"
        Component cabin2 = new Cabin(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        blue.getShip().weldComponent(cabin2, 2,4); // right of starting cabin
        cabin2.setPrimaryInfo(Type.HUMAN.ordinal());

        game.getFlightboard().placeRocket(1, blue.getRocket());
        game.getFlightboard().placeRocket(2, red.getRocket());
        game.setState(State.FLIGHT);

        card = new Epidemic(game, game.getContext(),1,0,0,0,"img");
        game.getContext().setCurrentCard(card);
    }

    @Test
    void testSetUpInvolvesOnlyAffectedPlayers() {
        card.setUp();
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
        assertEquals(Choice.CREW_CHOICE, game.getContext().getChoice());
        assertTrue(game.getContext().getPlayersInvolved().contains(blue));
        assertFalse(game.getContext().getPlayersInvolved().contains(red));
    }

    @Test
    void testHandleCrewChoiceFlowToEnd() {
        card.setUp();
        card.handleCrewChoice(game, blue, true, 0, 0, 2, 3, 1);
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());

        card.handleCrewChoice(game, blue, true, 0, 0, 2, 4, 1);
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
    }

    @Test
    void testEndEmptiesPlayersInvolved() {
        card.end();
        assertTrue(game.getContext().getPlayersInvolved().isEmpty());
        assertEquals(ContextType.SETUP, game.getContext().getCurrentContextType());
        //should do nothing
        card.show();
        card.criterion();
        card.attack();
        card.penalty();
        card.reward();
    }
}