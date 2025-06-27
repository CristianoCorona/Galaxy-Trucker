package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenSpaceTest {

    private static Game game;
    private static OpenSpace openSpace;

    private static Player blue;
    private static Player red;

    private static final Connector uni    = new UniversalPipe();
    private static final Connector two    = new TwoPipe();
    private static final Connector one    = new OnePipe();
    private static final Connector smooth = new SmoothSide();

    @BeforeAll
    static void init() throws Exception {
        game = new IntermediateFlight();
        game.addPlayer("BLUE", PlayerColor.BLUE);
        game.addPlayer("RED",  PlayerColor.RED);
        blue = game.getPlayerFromColor(PlayerColor.BLUE);
        red  = game.getPlayerFromColor(PlayerColor.RED);

        buildBlueShip();
        buildRedShip();

        Context ctx = game.getContext();
        buildPlayDeck(); //have to create it otherwise won't run

        game.setState(State.ASSEMBLING);
        game.getHourglass().start();
        game.placeRocket(PlayerColor.BLUE, 1);
        game.placeRocket(PlayerColor.RED,  2);

        openSpace = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        openSpace.setUp();
        ctx.setCurrentCard(openSpace);

    }

    //BUILDERS
    private static void buildBlueShip() throws InvalidSpaceExc {
        Ship shipBlue = blue.getShip();

        // Cabina extra con alieno arancione
        Component cabin = new Cabin(smooth, smooth, uni, uni);
        Component orangeAlien = new LifeSupportSystem(smooth, uni, smooth, uni, "Orange");
        shipBlue.weldComponent(cabin, 2, 1);
        shipBlue.weldComponent(orangeAlien, 2, 2);
        blue.addCrewmate(2, 1, 2); // tipo 2 = alieno arancione

        // Engines singoli
        Component leftBack   = new Engine(uni,  smooth, smooth, one);  // (3,1)
        Component centralBack= new Engine(uni,  one,   smooth, one);  // (3,3)
        Component rightBack  = new Engine(smooth, one, smooth, smooth); // (3,4)
        shipBlue.weldComponent(leftBack,   3, 1);
        shipBlue.weldComponent(centralBack,3, 3);
        shipBlue.weldComponent(rightBack,  3, 4);

        // DoubleEngine
        Component doubleEngine = new DoubleEngine(smooth, one, smooth, one);
        shipBlue.weldComponent(doubleEngine, 3, 2);

        // Battery con 3 celle
        Component batteries = new BatteryComponent(smooth, uni, smooth, smooth, 3);
        shipBlue.weldComponent(batteries, 2, 4);
    }

    private static void buildRedShip() throws InvalidSpaceExc {
        Ship shipRed = red.getShip();
        Component engine = new Engine(uni, smooth, smooth, smooth);
        shipRed.weldComponent(engine, 3, 3);
    }

    private static void buildPlayDeck(){
        Context ctx = game.getContext();

        /* TEMPORANEO */

        Card scry = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry2= new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry3 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");

        ArrayList<Card> scrydeck1 = new ArrayList<>();
        scrydeck1.add(scry);
        scrydeck1.add(scry2);
        scrydeck1.add(scry3);
        Card scry4 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry5 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry6 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry7 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry8 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        Card scry9 = new OpenSpace(game, ctx, 2, 0, 0, 0, "test");
        ArrayList<Card> scrydeck2 = new ArrayList<>();
        ArrayList<Card> scrydeck3 = new ArrayList<>();
        scrydeck2.add(scry4);
        scrydeck2.add(scry5);
        scrydeck2.add(scry6);
        scrydeck3.add(scry7);
        scrydeck3.add(scry8);
        scrydeck3.add(scry9);
        game.getFlightboard().setScryDeck(scrydeck1,0);
        game.getFlightboard().setScryDeck(scrydeck2, 1);
        game.getFlightboard().setScryDeck(scrydeck3, 2);

    }

    //tests
    @BeforeEach
    void resetGameState() {
        game.setState(State.RESOLVING_CARD);
        game.getContext().reset();
        game.getContext().setCurrentCard(openSpace);
    }

    @Test
    void testEnginePowerComputation() {
        game.getContext().setCurrentContextType(ContextType.CRITERION);
        openSpace.setUp();
        openSpace.effect(); //while im in ContextType.CRITERION it should invoke openSpace.criterion()
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType()); //should be choice because blue can choose to use doubleEngine

        int bluePower = blue.computeCriterion(CriterionType.ENGINE_POWER);
        int redPower  = red.computeCriterion(CriterionType.ENGINE_POWER);
        assertEquals(5, bluePower, "Blue dovrebbe avere 5 di potenza motrice");
        assertEquals(1, redPower,  "Red dovrebbe avere 1 di potenza motrice");
    }

    @Test
    void testCriterionSetsChoiceNeeded() {
        openSpace.setUp();
        openSpace.show();
        openSpace.criterion(); // Blue è currentPlayer

        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType(), "with a doubleEngine and batteries available context should require a choice");
        assertEquals(Choice.BATTERY_CHOICE, game.getContext().getChoice());
        assertTrue(blue.getChoiceNeeded());
    }

    @Test
    void testRewardMovement_NoBattery() {
        //computings basic engine power
        blue.computeCriterion(CriterionType.ENGINE_POWER);
        red.computeCriterion(CriterionType.ENGINE_POWER);

        //reward for Blue
        openSpace.setUp();
        openSpace.show();
        openSpace.criterion();
        openSpace.choice(); //Blue decides not to use batteries
        openSpace.reward();

        assertEquals(13, blue.getRocket().getPosition());
        assertEquals(6, red.getRocket().getPosition());
    }

    @Test
    void testImproveCriterionWithBattery() throws Exception {
        openSpace.setUp();
        openSpace.show();
        game.getContext().setCurrentCriterion(CriterionType.ENGINE_POWER);
        openSpace.criterion();

        List<Player> players = new ArrayList<>();
        players.add(blue);
        game.getContext().setPlayersInvolved(players);
        assertTrue(blue.getUsedForImprovement().isEmpty());

        //uses battery on doubleEngine
        game.improveCriterion(PlayerColor.BLUE, 2,4, 3,2);

        red.computeCriterion(CriterionType.ENGINE_POWER);
        assertEquals(7, blue.getEnginePower(), "Potenza dopo batteria deve essere 7");
        assertEquals(1, red.getEnginePower());
        assertFalse(blue.getChoiceNeeded(), "Dopo aver usato l'unico DoubleEngine non servono altre scelte");
        assertTrue(blue.getUsedForImprovement().isEmpty());
    }


    @Test
    void testRewardMovement_WithBattery() throws Exception {
        openSpace.setUp();
        openSpace.show();
        openSpace.criterion();
        game.improveCriterion(PlayerColor.BLUE, 2,4, 3,2); // Ora potenza 7

        openSpace.reward();
        assertEquals(13 , blue.getRocket().getPosition());

        //should do nothing
        openSpace.attack();
        openSpace.penalty();
    }

    @Test
    void testRemoveFromBoardThrowsEmptyExc() {
        FlightBoard board = game.getFlightboard();
        assertThrows(EmptyExc.class, () -> board.removeFromBoard(23));
    }

    @Test
    void testImproveCriterionWrongComponent() {
        //tries to improve cannon power on a double engine
        assertThrows(InvalidComponentExc.class, () -> blue.improveCriterion(CriterionType.CANNON_POWER, 3,2, 2,4));
    }

}