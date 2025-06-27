package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class MeteorSwarmTest {
    private Game game;
    private MeteorSwarm card;

    @BeforeEach
    void setup() throws Exception {
        game = new IntermediateFlight();
        //due giocatori basilari
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED", PlayerColor.RED);

        // equip starting cabins with 2 humans to avoid handleLoss() at END
        Component blueCabin = game.getPlayerFromColor(PlayerColor.BLUE).getShip().getFromGrid(2,3).get();
        blueCabin.setPrimaryInfo(Type.HUMAN.ordinal());
        Component redCabin = game.getPlayerFromColor(PlayerColor.RED).getShip().getFromGrid(2,3).get();
        redCabin.setPrimaryInfo(Type.HUMAN.ordinal());

        // Place rockets on the flight board to ensure valid positions during handleLoss()
        // We put BLUE at starting position 1 (furthest back) and RED at position 2.
        game.getFlightboard().placeRocket(1, game.getPlayerFromColor(PlayerColor.BLUE).getRocket());
        game.getFlightboard().placeRocket(2, game.getPlayerFromColor(PlayerColor.RED).getRocket());

        //Saltiamo direttamente alla fase di volo con navi valide per semplicità
        game.setState(State.FLIGHT);

        //un solo meteorite large cannon che non richiede scelte
        Hit meteor = new Hit(Orientation.NORTH, HitType.LARGE_CANNON);
        card = new MeteorSwarm(game, game.getContext(), 1,0,0,0, List.of(meteor), "img");
        game.getContext().setCurrentCard(card);
    }

    @Test
    void testMeteorSwarmEndsWithoutChoices() {
        // sequence through phases
        card.setUp(); //SETUP -> SHOW
        assertEquals(ContextType.SHOW, game.getContext().getCurrentContextType());

        card.show(); // SHOW -> ATTACK
        card.attack(); // -> PENALTY
        card.penalty();

        // Dopo la penality, non ci sono altri meteoriti: il ContextType passa a END
        assertEquals(ContextType.END, game.getContext().getCurrentContextType());
        //should do nothing
        card.reward();
        card.criterion();
        assertEquals(ContextType.END, game.getContext().getCurrentContextType());
    }
}