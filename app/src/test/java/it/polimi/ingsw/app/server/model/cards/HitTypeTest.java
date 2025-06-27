package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class HitTypeTest {

    private Player buildPlayer() {
        boolean[][] constraints = {
                {true,true,true,true,true,true,true},
                {true,true,true,true,true,true,true},
                {true,true,true,true,true,true,true},
                {true,true,true,true,true,true,true},
                {true,true,true,true,true,true,true}
        };
        return new Player(PlayerColor.BLUE, "TEST", constraints);
    }

    //SMALL_METEOR with smooth side: no choice, player safe
    @Test
    void smallMeteorSmoothSide() throws Exception {
        Player p = buildPlayer();
        Component target = new StructuralModule(new SmoothSide(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        p.getShip().weldComponent(target, 1, 3);

        boolean choice = HitType.SMALL_METEOR.requiresChoice(p, target, Orientation.NORTH);

        assertFalse(choice);
        assertTrue(p.getShipSafe());
        assertFalse(p.getChoiceNeeded());
    }

    //LARGE_METEOR with oriented Cannon: safe, no choice
    @Test
    void largeMeteorWithCannon() throws Exception {
        Player p = buildPlayer();
        Component cannon = new Cannon(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        p.getShip().weldComponent(cannon, 1, 3);

        boolean choice = HitType.LARGE_METEOR.requiresChoice(p, cannon, Orientation.NORTH);

        assertFalse(choice);
        assertTrue(p.getShipSafe());
        assertFalse(p.getChoiceNeeded());
    }

    //LARGE_METEOR with DoubleCannon and batteries: choice required
    @Test
    void largeMeteorDoubleCannonRequiresChoice() throws Exception {
        Player p = buildPlayer();
        Component dc = new DoubleCannon(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        Component bat = new BatteryComponent(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), 2);
        p.getShip().weldComponent(dc, 1, 3);
        p.getShip().weldComponent(bat, 1, 4);

        boolean choice = HitType.LARGE_METEOR.requiresChoice(p, dc, Orientation.NORTH);

        assertTrue(choice);
        assertTrue(p.getShipSafe());
        assertTrue(p.getChoiceNeeded());
    }

    //LARGE_CANNON hit: always bad, no choice possible
    @Test
    void largeCannonHit() throws Exception {
        Player p = buildPlayer();
        Component target = new StructuralModule(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        p.getShip().weldComponent(target, 1, 3);

        boolean choice = HitType.LARGE_CANNON.requiresChoice(p, target, Orientation.NORTH);

        assertFalse(choice);
        assertFalse(p.getShipSafe());
        assertFalse(p.getChoiceNeeded());
    }

    //SMALL_CANNON with Shield and batteries: requires choice
    @Test
    void smallCannonShieldRequiresChoice() throws Exception {
        Player p = buildPlayer();
        Component shield = new ShieldGenerator(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe());
        Component bat = new BatteryComponent(new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), new UniversalPipe(), 1);
        p.getShip().weldComponent(shield, 1, 3);
        p.getShip().weldComponent(bat, 1, 4);

        boolean choice = HitType.SMALL_CANNON.requiresChoice(p, shield, Orientation.NORTH);

        assertTrue(choice);
        assertTrue(p.getShipSafe());
        assertTrue(p.getChoiceNeeded());
    }
}