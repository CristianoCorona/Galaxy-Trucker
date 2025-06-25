package it.polimi.ingsw.app.server.model.game;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
class IntermediateFlightTest {
    private Game tested_game;

    @BeforeEach
    void setUp(){
        tested_game = new IntermediateFlight();
    }

    @Test
    void IntermediateFlightConstructor(){
        assertEquals(24, tested_game.getFlightboard().getBoard_track().size());
        ArrayList<Rocket> rockets_track = tested_game.getFlightboard().getBoard_track();
        assertEquals(Collections.frequency(rockets_track, null), rockets_track.size());
        assertFalse(tested_game.isFirstFlight());
        assertEquals(State.SET_UP, tested_game.getCurr_state());
        assertTrue(tested_game.getActive_players().isEmpty());
        assertTrue(tested_game.getSecret_components().isEmpty());
        assertTrue(tested_game.getSeen_components().isEmpty());

    }

    @Test
    void addPlayer() {
        //la differenza di addPlayer di IntermediateFlight è che la ship ha dei constraints diversi. per il resto è uguale
        assertTrue(tested_game.getActive_players().isEmpty());
        assertTrue(tested_game.getStarting_player().isEmpty());

        tested_game.setState(State.ASSEMBLING);
        assertThrows(InvalidStateExc.class, ()-> tested_game.addPlayer("Gimmo", PlayerColor.BLUE)); //should not be able to addPlayers after SETUP phase

        tested_game.setState(State.SET_UP); //go back to setup phase
        tested_game.addPlayer("Batman", PlayerColor.BLUE);
        tested_game.addPlayer("Cristiano", PlayerColor.RED);
        tested_game.addPlayer("Lorenzo", PlayerColor.GREEN);

        assertThrows(NoMoreSpaceExc.class, ()-> tested_game.addPlayer("StessoColore", PlayerColor.GREEN)); //should not be able to add 2 players with same PlayerColo

        tested_game.addPlayer("Mattia", PlayerColor.YELLOW);

        assertThrows(NoMoreSpaceExc.class, ()-> tested_game.addPlayer("EccessoPlayer", PlayerColor.BLUE)); //should not be able to add more than 4 players
        assertEquals(4,tested_game.getActive_players().size()); //checking if all players have been added correctly to ArrayList
        assertEquals(4, tested_game.getStarting_player().size()); //checking if all players have been added to HashMap

        //right now there are 4 players: Batman(BLUE), Cristiano(RED), Lorenzo (GREEN), Mattia(YELLOW).
        assertNotNull(tested_game.getPlayerFromColor(PlayerColor.BLUE).getShip()); //checking if a player's Ship is created correctly
    }

    @Test
    void test_Decks() throws IOException {
        //test for: setDecks(), scryPrepDecks(), stopScrying(), shufflePlayDeck()
        tested_game.addPlayer("playerblue", PlayerColor.BLUE);
        tested_game.addPlayer("red", PlayerColor.RED);
        tested_game.addPlayer("green", PlayerColor.GREEN);
        //corretto con gli input stream
        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Card.json")) {
            assertNotNull(jsonStream, "File JSON non trovato!");
            tested_game.setDecks(jsonStream);
            assertFalse(tested_game.getFlightboard().getPlayDeck().isEmpty());
        }

        assertThrows(InvalidStateExc.class, ()-> tested_game.scryPrepDeck(PlayerColor.GREEN, 0));

        tested_game.setState(State.ASSEMBLING);

        tested_game.getPlayerFromColor(PlayerColor.GREEN).setShipReady(true);
        assertThrows(AlreadyFinishedExc.class, ()-> tested_game.scryPrepDeck(PlayerColor.GREEN, 0));
        tested_game.getPlayerFromColor(PlayerColor.GREEN).setShipReady(false);

        tested_game.scryPrepDeck(PlayerColor.BLUE, 1);
        assertTrue(tested_game.getPlayerFromColor(PlayerColor.BLUE).getScryDeck().isPresent());

        assertThrows(DeckAlreadyTakenExc.class, ()-> tested_game.scryPrepDeck(PlayerColor.RED, 1)); //sta provando a scrutare un deck già preso da un altro player

        tested_game.scryPrepDeck(PlayerColor.GREEN, 2);
        assertTrue(tested_game.getPlayerFromColor(PlayerColor.GREEN).getScryDeck().isPresent());

        tested_game.stopScrying(PlayerColor.BLUE);
        assertTrue(tested_game.getPlayerFromColor(PlayerColor.BLUE).getScryDeck().isEmpty());
        assertThrows(HandEmptyExc.class, ()->tested_game.stopScrying(PlayerColor.BLUE));

        tested_game.scryPrepDeck(PlayerColor.RED,1); //ora non dovrebbe dare problemi, perchè il deck è ora disponibile
        assertTrue(tested_game.getPlayerFromColor(PlayerColor.RED).getScryDeck().isPresent());
        assertThrows(HandFullExc.class, ()-> tested_game.scryPrepDeck(PlayerColor.RED,2)); //il rosso ha già un deck in mano quindi non dovrebbe poterne guardare un altro

        tested_game.setState(State.PREPARING_FLIGHT); //random
        assertThrows(InvalidStateExc.class, ()-> tested_game.stopScrying(PlayerColor.RED));
        tested_game.setState(State.ASSEMBLING);

        tested_game.stopScrying(PlayerColor.RED);
        tested_game.stopScrying(PlayerColor.GREEN);

        assertThrows(IllegalStateException.class, ()-> tested_game.shufflePlayDeck());
        tested_game.setState(State.PREPARING_FLIGHT);
        tested_game.shufflePlayDeck();
        assertEquals(12, tested_game.getFlightboard().getPlayDeck().size());
    }

    @Test
    void componentToSideBoard() throws IOException {
        //ha solo 2 spazi, una volta che riprovi ad aggiungere dopo aver raggiunto il max lancia NoMoreSpaceExc
        tested_game.addPlayer("player", PlayerColor.BLUE);

        //parte di Test_setSecretPile()

        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json")) {
            assertNotNull(jsonStream, "File Components.json non trovato");
            assertTrue(tested_game.getSecret_components().isEmpty());

            tested_game.setSecretPile(jsonStream);

            assertFalse(tested_game.getSecret_components().isEmpty());
            assertEquals(152, tested_game.getSecret_components().size());
        }

        assertThrows(InvalidStateExc.class, ()-> tested_game.componentToSideBoard(PlayerColor.BLUE));
        tested_game.setState(State.ASSEMBLING);
        tested_game.pickSecretComponent(PlayerColor.BLUE);
        tested_game.componentToSideBoard(PlayerColor.BLUE);
        tested_game.pickSecretComponent(PlayerColor.BLUE);
        tested_game.componentToSideBoard(PlayerColor.BLUE);
        assertThrows(HandEmptyExc.class, ()-> tested_game.componentToSideBoard(PlayerColor.BLUE));
        tested_game.pickSecretComponent(PlayerColor.BLUE);
        assertThrows(NoMoreSpaceExc.class, ()-> tested_game.componentToSideBoard(PlayerColor.BLUE));

    }

    @Test
    void componentFromSideBoard() throws IOException {
        tested_game.addPlayer("blue", PlayerColor.BLUE);



        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json")) {
            assertNotNull(jsonStream, "File Components.json non trovato");
            assertTrue(tested_game.getSecret_components().isEmpty());
            tested_game.setSecretPile(jsonStream);
            assertFalse(tested_game.getSecret_components().isEmpty());
            assertEquals(152, tested_game.getSecret_components().size());
        }


        assertThrows(InvalidStateExc.class, ()-> tested_game.componentFromSideBoard(PlayerColor.BLUE,1));
        tested_game.setState(State.ASSEMBLING);
        tested_game.pickSecretComponent(PlayerColor.BLUE);
        tested_game.componentToSideBoard(PlayerColor.BLUE);
        tested_game.pickSecretComponent(PlayerColor.BLUE);
        assertThrows(HandFullExc.class, ()-> tested_game.componentFromSideBoard(PlayerColor.BLUE,0));
        tested_game.componentToSideBoard(PlayerColor.BLUE);
        tested_game.componentFromSideBoard(PlayerColor.BLUE,1);
        assertThrows(HandFullExc.class, ()-> tested_game.pickSecretComponent(PlayerColor.BLUE));
        tested_game.weldComponent(PlayerColor.BLUE, 3,2, Orientation.NORTH); //correctly picks up the component and welds it

    }

    @Test
    void assignPodiumBonus() {
        tested_game.addPlayer("arrivaPrimo", PlayerColor.BLUE);
        tested_game.addPlayer("arrivaSecondo", PlayerColor.RED);
        tested_game.addPlayer("arrivaTerzo", PlayerColor.GREEN);
        tested_game.addPlayer("arrivaQuarto", PlayerColor.YELLOW);

        assertEquals(0, tested_game.getPlayerFromColor(PlayerColor.BLUE).getCredits());
        assertEquals(0, tested_game.getPlayerFromColor(PlayerColor.RED).getCredits());
        assertEquals(0, tested_game.getPlayerFromColor(PlayerColor.GREEN).getCredits());
        assertEquals(0, tested_game.getPlayerFromColor(PlayerColor.YELLOW).getCredits());

        tested_game.getPlayerFromColor(PlayerColor.BLUE).setPosition(1);
        tested_game.getPlayerFromColor(PlayerColor.RED).setPosition(2);
        tested_game.getPlayerFromColor(PlayerColor.GREEN).setPosition(3);
        tested_game.getPlayerFromColor(PlayerColor.YELLOW).setPosition(4);

        assertThrows(IllegalStateException.class, ()-> tested_game.assignPodiumBonus());

        tested_game.setState(State.ENDGAME);
        tested_game.assignPodiumBonus();

        assertEquals(8, tested_game.getPlayerFromColor(PlayerColor.BLUE).getCredits());
        assertEquals(6, tested_game.getPlayerFromColor(PlayerColor.RED).getCredits());
        assertEquals(4, tested_game.getPlayerFromColor(PlayerColor.GREEN).getCredits());
        assertEquals(2, tested_game.getPlayerFromColor(PlayerColor.YELLOW).getCredits());
    }

    @Test
    void assignBestShipBonus() {

        Connector two = new TwoPipe();
        Connector one = new OnePipe();
        Connector uni = new UniversalPipe();
        Connector smooth = new SmoothSide();

        //nave migliore ha 3 connettori esposti
        Component OneExposedRight = new StructuralModule(two, one, smooth, smooth);
        Component NotExposedLeft = new StructuralModule(smooth, smooth, smooth, one);

        //l'altra nave ha 7 connettori esposti
        Component threeExposedRight = new StructuralModule(one, one, one, two);
        Component twoExposedLeft = new StructuralModule(two, smooth, two, one);

        tested_game.addPlayer("naveMigliore", PlayerColor.BLUE);
        tested_game.addPlayer("aCaso", PlayerColor.RED);

        Player migliore = tested_game.getPlayerFromColor(PlayerColor.BLUE);
        Player filler = tested_game.getPlayerFromColor(PlayerColor.RED);

        migliore.setCurrentPick(OneExposedRight);
        migliore.weldComponent(2,4);
        migliore.setCurrentPick(NotExposedLeft);
        migliore.weldComponent(2,2);

        filler.setCurrentPick(threeExposedRight);
        filler.weldComponent(2,4);
        filler.setCurrentPick(twoExposedLeft);
        filler.weldComponent(2,2);

        assertThrows(IllegalStateException.class, ()-> tested_game.assignBestShipBonus());
        migliore.setPosition(2);
        filler.setPosition(1);
        tested_game.setState(State.ENDGAME);
        tested_game.assignBestShipBonus();
        assertEquals(4, tested_game.getPlayerFromColor(PlayerColor.BLUE).getCredits());
        assertEquals(0, tested_game.getPlayerFromColor(PlayerColor.RED).getCredits());
    }

    @Test
    void isFirstFlight() {
        assertFalse(tested_game.isFirstFlight());
    }

    //todo
    @Test
    void testFlipHourGlass() throws Exception {
        HourGlass hourGlass = tested_game.getHourglass();
        tested_game.addPlayer("flip", PlayerColor.BLUE);
        Player player = tested_game.getPlayerFromColor(PlayerColor.BLUE);
        assertEquals(2, hourGlass.getRemainingFlips()); //hourGlass should be created correctly with 2 remaining flips
    }

}