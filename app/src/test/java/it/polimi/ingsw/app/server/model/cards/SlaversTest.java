package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.UniversalPipe;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class SlaversTest {
    private Game game;
    private Player blue;
    private Player red;

    private Slavers cardLowStr; // strength 1 -> BLUE wins
    private Slavers cardHighStr; // strength 10 -> BLUE loses

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED", PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        //blue cannon power 1
        Component cannon = new Cannon(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        blue.getShip().weldComponent(cannon,1,3);

        //red has no cannons,power 0 to remain looser in second card scenario

        game.getFlightboard().placeRocket(1, blue.getRocket());
        game.getFlightboard().placeRocket(2, red.getRocket());

        game.setState(State.FLIGHT);

        cardLowStr = new Slavers(game, game.getContext(),1,1,2,1,1,"img"); // strength 1
        cardHighStr = new Slavers(game, game.getContext(),1,1,2,1,10,"img"); // strength 10
    }

    @Test
    void testWinningPathSetsChoice() {
        game.getContext().setCurrentCard(cardLowStr);
        cardLowStr.setUp();
        // assume current player is BLUE
        cardLowStr.show(); // compute power
        // player has no DoubleCannon hence no BATTERY_CHOICE; we manually trigger criterion
        cardLowStr.criterion();
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
        // simulate accepting reward
        cardLowStr.handleYesOrNoChoice(game, blue,true,0,0,0,0,0);
        assertEquals(2, blue.getCredits());
    }

    @Test
    void testLosingPathTriggersPenalty() {
        game.getContext().setCurrentCard(cardHighStr);
        cardHighStr.setUp();
        cardHighStr.show();
        cardHighStr.criterion();
        cardHighStr.penalty();
        assertEquals(Choice.CREW_CHOICE, game.getContext().getChoice());
        assertFalse(game.getContext().getPlayersInvolved().contains(blue));
    }

    @Test
    void testEndRemovesZeroCrewOrLapped() {
        // make BLUE have 0 crew
        Component blueCab = blue.getShip().getFromGrid(2,3).get();
        try {
            blueCab.removeUnit(blueCab.getPrimaryInfo());
        } catch (Exception ignored) {}
        // move RED ahead so BLUE is lapped
        blue.setPosition(3);
        red.setPosition(1);
        cardHighStr.end();
        assertFalse(game.getActive_players().contains(blue));
    }
}