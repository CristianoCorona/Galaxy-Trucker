package it.polimi.ingsw.app.server.model.game;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


public class FirstFlightTest {
    private Game tested_game;
    private static Game shipTest_Game;
    private static Player player1;
    private static Player player2;
    private static Player player3;

    private final static Connector uni = new UniversalPipe();
    private final static Connector two = new TwoPipe();
    private final static Connector one = new OnePipe();
    private final static Connector smooth = new SmoothSide();

    @BeforeAll
    public static void playerShipSetUp(){
        shipTest_Game = new FirstFlight();
        shipTest_Game.addPlayer("player1", PlayerColor.GREEN);
        shipTest_Game.addPlayer("player2", PlayerColor.RED);
        shipTest_Game.addPlayer("player3", PlayerColor.BLUE);

        player1 = shipTest_Game.getPlayerFromColor(PlayerColor.GREEN);
        Ship ship1 = player1.getShip();

        player2 = shipTest_Game.getPlayerFromColor(PlayerColor.RED);
        Ship ship2 = player2.getShip();

        player3 = shipTest_Game.getPlayerFromColor(PlayerColor.BLUE);
        Ship ship3 = player3.getShip();

        //invalidShip
        Component invalidConn = new StructuralModule(smooth,smooth,smooth,smooth);

        //common
        Component cabin = new Cabin(two, one, one, smooth);
        Component fillerModule1 = new StructuralModule(smooth, uni, uni, smooth);
        Component fillerModule2 = new StructuralModule(smooth, uni, uni, smooth);
        Component rotateModule = new StructuralModule(smooth, uni, uni, smooth);

        //ship1 specific components
        Component leftCargo1 = new CargoHold(smooth, smooth, uni, uni, 3);
        Component specialCargo1 = new SpecialCargoHold(two, smooth, smooth, one, 2);
        Component destroyModule1 = new StructuralModule(uni, uni, uni, uni);  //using this just to increase destroyedComponents counter
        Component destroyModule2 = new StructuralModule(uni, uni, uni, uni);
        Component destroyModule3 = new StructuralModule(uni, uni, uni, uni);

        //ship2 specific components
        Component upCargo2 = new CargoHold(two, smooth, two, two, 3);
        Component leftCargo2 = new CargoHold(smooth, smooth, uni, uni, 2);
        Component sDownCargo2 = new SpecialCargoHold(two, smooth, smooth, smooth, 1);
        Component destroyModule4 = new StructuralModule(uni, uni, uni, uni);
        Component destroyModule5 = new StructuralModule(uni, uni, uni, uni);
        Component destroyModule6 = new StructuralModule(uni, uni, uni, uni);

        //ship3 specific components
        Component upSCargo3 = new SpecialCargoHold(two, smooth, two, two, 2);
        Component destroyModule7 = new StructuralModule(uni, uni, uni, uni);
        Component destroyModule8 = new StructuralModule(uni, uni, uni, uni);

        //Setup della ship di player1: ha 3 connettori esposti (BEST SHIP)
        ship1.weldComponent(leftCargo1, 2, 2);
        ship1.weldComponent(specialCargo1, 3, 3);
        ship1.weldComponent(cabin, 3, 4);
        ship1.weldComponent(fillerModule1, 2, 4);
        ship1.weldComponent(fillerModule2, 1, 3);
        ship1.weldComponent(destroyModule1, 1, 2); //to-be-destroyed component
        ship1.weldComponent(destroyModule2,3,2); //same
        ship1.weldComponent(destroyModule3,4,4); //same
        ship1.weldComponent(invalidConn, 3, 1);

        //questo è il player2 con 4 connettori esposti
        ship2.weldComponent(upCargo2, 1, 3);
        ship2.weldComponent(leftCargo2, 2, 2);
        ship2.weldComponent(sDownCargo2, 3, 3);
        ship2.weldComponent(cabin, 3, 4);
        ship2.weldComponent(fillerModule1, 2, 4);
        ship2.weldComponent(destroyModule4, 0, 3); //to be destroyed
        ship2.weldComponent(destroyModule5,1,4); //same
        ship2.weldComponent(destroyModule6,4,4); //same

        //questo è il player3 con 6 connettori esposti
        ship3.weldComponent(upSCargo3, 1, 3);
        ship3.weldComponent(fillerModule1,2,4);
        rotateModule.leftRotate();
        ship3.weldComponent(rotateModule, 2, 2);
        ship3.weldComponent(cabin,3,4);
        ship3.weldComponent(destroyModule7,0,3); //to be destroyed
        ship3.weldComponent(destroyModule8,1,4); //same

        //questi sono metodi che non vengono implementati in FirstFlight a causa della specifica del gioco
        shipTest_Game.componentFromSideBoard(PlayerColor.GREEN, 0);
        assertThrows(InvalidStateExc.class, ()->shipTest_Game.componentToSideBoard(PlayerColor.RED));
        shipTest_Game.scryPrepDeck(PlayerColor.GREEN, 0);
        shipTest_Game.stopScrying(PlayerColor.GREEN);
    }

    @BeforeEach
    public void setUp(){
        tested_game = new FirstFlight();
    }

    @Test
    public void test_FirstFlightConstructor(){
        FlightBoard flightboard = tested_game.getFlightboard();
        ArrayList<Rocket> rockets_track = flightboard.getBoard_track();
        assertEquals(Collections.frequency(rockets_track, null), rockets_track.size()); //controlla che inizialmente venga creata una track correttamente vuota

        assertTrue(tested_game.isFirstFlight());
        assertEquals(State.SET_UP, tested_game.getCurr_state());
        assertTrue(tested_game.getActive_players().isEmpty());
        assertTrue(tested_game.getSecret_components().isEmpty());
        assertTrue(tested_game.getSeen_components().isEmpty());
    }

    @Test
    public void test_addPlayers(){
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
    public void test_removePlayer(){
        tested_game.addPlayer("Spiderman", PlayerColor.RED);
        tested_game.addPlayer("Hulk", PlayerColor.GREEN);
        assertEquals(2, tested_game.getActive_players().size());
        assertEquals(2, tested_game.getStarting_player().size()); //checking if starting players have been added correctly

        tested_game.removeActivePlayer("Hulk");
        assertEquals(1, tested_game.getActive_players().size());  //Hulk has been removed, should not be active
        assertEquals(2, tested_game.getStarting_player().size()); //He's been removed, but he still was a starting_player (should be kept for resiliency)

        assertThrows(IllegalArgumentException.class, ()-> tested_game.removeActivePlayer("Batman")); //This player doesn't exist, so Exc should be thrown
        assertThrows(IllegalArgumentException.class, ()-> tested_game.removeActivePlayer("Hulk")); //This player has already been removed
        assertEquals(1, tested_game.getActive_players().size());
        assertNotNull(tested_game.getPlayerFromColor(PlayerColor.GREEN)); //Hulk has not been removed from HashMap
        assertNotNull(tested_game.getActive_players().get(0)); //double checking if Spiderman has remained untouched (untouchable GOAT)

    }

    @Test
    public void test_restorePlayer(){
        assertThrows(IllegalArgumentException.class, ()-> tested_game.restoreActivePlayer("Spiderman")); //spiderman still doesn't exist in this test, should not let you restore not-starter players

        tested_game.addPlayer("Spiderman", PlayerColor.RED);
        tested_game.addPlayer("Hulk", PlayerColor.GREEN);

        assertEquals(2, tested_game.getActive_players().size());
        assertEquals(2, tested_game.getStarting_player().size());

        tested_game.removeActivePlayer("Spiderman");

        assertEquals(1, tested_game.getActive_players().size());
        assertEquals(2, tested_game.getStarting_player().size());

        assertThrows(IllegalArgumentException.class, ()-> tested_game.restoreActivePlayer("Hulk")); //Hulk is still an active player

        tested_game.restoreActivePlayer("Spiderman");
        assertEquals(2, tested_game.getActive_players().size()); //Active players should go back to being 2 now
        assertEquals(2, tested_game.getStarting_player().size()); //Triple checking that restorePlayer() doesn't mess with starting_players

    }

    @Test
    public void test_sellGoods(){
        assertThrows(MethodNotFoundExc.class, ()-> player1.getComponent(1,3).get().getPrimaryInfo());
        player1.destroyComponent(1,2); //player1 should get 3 credits removed as penalty
        player1.destroyComponent(3,2);
        player1.destroyComponent(4,4);

        player2.destroyComponent(0,3); //player2 should get 3 credits removed as penalty
        player2.destroyComponent(1,4);
        player2.destroyComponent(4,4);

        player3.destroyComponent(0,3); //player3 should get 2 credits removed as penalty for destroyed components
        player3.destroyComponent(1,4);

        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.checkLegal(PlayerColor.GREEN));
        shipTest_Game.setState(State.VALIDATION);
        shipTest_Game.checkLegal(PlayerColor.GREEN);
        shipTest_Game.checkLegal(PlayerColor.RED);
        shipTest_Game.checkLegal(PlayerColor.BLUE);


        player1.addToComponent(2,2,2); //aggiungo 3 gialli
        player1.addToComponent(2,2,2);
        player1.addToComponent(2,2,2);
        player1.addToComponent(3,3,3); //aggiungo 2 rossi
        player1.addToComponent(3,3,3);
        //player1 has 2 reds + 3 yellows (17 credits total)

        player2.addToComponent(1,2,2);
        player2.addToComponent(1,2,2);
        player2.addToComponent(1,1,3);
        player2.addToComponent(0,1,3);
        player2.addToComponent(1,1,3);
        player2.addToComponent(3,3,3); //1 rosso
        //player2 has 4 greens + 1 blue + 1 red (13 credits total)

        player3.addToComponent(3,1,3);
        player3.addToComponent(3,1,3);
        //player3 has 2 reds (8 credits total)

        player1.setPosition(2);
        player2.setPosition(3);
        player3.setPosition(1);
        assertFalse(player2.isLapped(3));
        assertTrue(player2.isLapped(2));

        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.sellGoods());

        shipTest_Game.setState(State.ENDGAME);
        shipTest_Game.sellGoods();

        assertEquals(17, player1.getCredits());
        assertEquals(13, player2.getCredits());
        assertEquals(8, player3.getCredits());

        ArrayList<Player> activePlayers = shipTest_Game.getActive_players();

        shipTest_Game.applyPenalty();

        assertEquals(14, player1.getCredits());
        assertEquals(10, player2.getCredits());
        assertEquals(6, player3.getCredits());

        shipTest_Game.orderActivePlayers();

        //player3 arriva 1° => ottiene 4 crediti extra
        //player1 arriva 2° => ottiene 3 crediti extra
        //player2 arriva 3° => ottiene 2 crediti extra
        shipTest_Game.assignPodiumBonus();
        assertEquals(10 ,player3.getCredits());
        assertEquals(17, player1.getCredits());
        assertEquals(12, player2.getCredits());

        //cambio temporaneamente a uno stato random solo per controllare che mi lanci l'eccezione nei seguenti metodi
        shipTest_Game.setState(State.FLIGHT);
        assertThrows(IllegalStateException.class, ()->shipTest_Game.assignPodiumBonus());
        assertThrows(IllegalStateException.class, ()->shipTest_Game.assignBestShipBonus());
        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.orderByCredits());
        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.applyPenalty());
        shipTest_Game.setState(State.ENDGAME);

        //player1 has best ship (the least amount of exposedConnectors)
        shipTest_Game.assignBestShipBonus();
        assertEquals(19 ,player1.getCredits());
        assertEquals(12, player2.getCredits());
        assertEquals(10, player3.getCredits());

        shipTest_Game.orderByCredits();
        assertEquals("player1", activePlayers.get(0).getNickname());
        assertEquals("player2", activePlayers.get(1).getNickname());
        assertEquals("player3", activePlayers.get(2).getNickname());
    }

    @Test
    public void test_addCrewmate(){
        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.addCrewmate(PlayerColor.GREEN,2,3,1)); //provo ad aggiungere un alieno nel volo di prova
        assertThrows(InvalidStateExc.class, ()-> shipTest_Game.addCrewmate(PlayerColor.RED,2,3,0)); //mi lancia l'eccezione InvalidState se mi trovo in uno stato diverso da PREPARING_FLIGHT (mi trovo in ENDGAME al momento)

        shipTest_Game.setState(State.PREPARING_FLIGHT);

        shipTest_Game.addCrewmate(PlayerColor.GREEN,2,3,0);
        assertEquals(Type.HUMAN, player1.getComponent(2,3).get().getType());

        assertEquals(State.PREPARING_FLIGHT, shipTest_Game.getCurr_state());

        shipTest_Game.addCrewmate(PlayerColor.GREEN,3,4,0);
        assertEquals(State.FLIGHT, shipTest_Game.getCurr_state()); //dopo che ho riempito le cabine di umani dovrebbe passare automaticamente a FLIGHT
    }

    @Test
    public void test_setSecretPile() throws IOException {
        tested_game.addPlayer("green", PlayerColor.GREEN);

        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json")) {
            assertNotNull(jsonStream, "File Components.json non trovato");
            assertTrue(tested_game.getSecret_components().isEmpty());

            tested_game.setSecretPile(jsonStream);

            assertFalse(tested_game.getSecret_components().isEmpty());
            assertEquals(152, tested_game.getSecret_components().size());
        }


        assertThrows(InvalidStateExc.class, ()-> tested_game.pickSeenComponent(PlayerColor.GREEN, 0));
        assertThrows(InvalidStateExc.class, ()-> tested_game.pickSecretComponent(PlayerColor.GREEN));
        assertThrows(InvalidStateExc.class, ()-> tested_game.discardComponent(PlayerColor.GREEN));
        assertThrows(InvalidStateExc.class, ()-> tested_game.weldComponent(PlayerColor.GREEN, 2,4, Orientation.NORTH));
        assertThrows(InvalidStateExc.class, ()-> tested_game.rightRotatePickedComponent(PlayerColor.GREEN));
        assertThrows(InvalidStateExc.class, ()-> tested_game.leftRotatePickedComponent(PlayerColor.GREEN));

        tested_game.setState(State.ASSEMBLING);
        assertThrows(EmptyExc.class, ()->tested_game.pickSeenComponent(PlayerColor.GREEN, 0 ));//non ho nemmeno pescato un secretComponent, per cui non ho nessun seenComponent

        tested_game.pickSecretComponent(PlayerColor.GREEN);
        int componentID = tested_game.getPlayerFromColor(PlayerColor.GREEN).getCurrentPick().getComponentID();
        assertThrows(HandFullExc.class, ()-> tested_game.placeRocket(PlayerColor.GREEN,1));
        assertEquals(151,tested_game.getSecret_components().size());
        tested_game.rightRotatePickedComponent(PlayerColor.GREEN);
        tested_game.leftRotatePickedComponent(PlayerColor.GREEN);
        tested_game.weldComponent(PlayerColor.GREEN, 3,3, Orientation.NORTH);
        assertEquals(componentID, tested_game.getPlayerFromColor(PlayerColor.GREEN).getComponent(3,3).get().getComponentID());

        assertThrows(HandEmptyExc.class, ()->tested_game.leftRotatePickedComponent(PlayerColor.GREEN));
        assertThrows(HandEmptyExc.class, ()->tested_game.rightRotatePickedComponent(PlayerColor.GREEN));

        tested_game.pickSecretComponent(PlayerColor.GREEN);
        assertEquals(150,tested_game.getSecret_components().size());
        assertThrows(HandFullExc.class, ()->tested_game.pickSecretComponent(PlayerColor.GREEN)); //mano già piena, ho già raccolto un pezzo

        assertTrue(tested_game.getSeen_components().isEmpty());
        tested_game.discardComponent(PlayerColor.GREEN); //dopo questa non dovrebbe essere empty seenComponents
        assertEquals(1,tested_game.getSeen_components().size());

        tested_game.pickSeenComponent(PlayerColor.GREEN, 0);
        tested_game.weldComponent(PlayerColor.GREEN, 3,4, Orientation.NORTH); //dopo questa non dovrei più avere nulla nei seenComponents
        assertEquals(0, tested_game.getSeen_components().size()); //dopo che l'ho weldato dovrebbe tornare vuota la seenComponents

        tested_game.pickSecretComponent(PlayerColor.GREEN);
        assertEquals(148,tested_game.getSecret_components().size()); //149esimo componente raccolto nell'espressione lambda a linea 481
        tested_game.discardComponent(PlayerColor.GREEN);
        assertEquals(1, tested_game.getSeen_components().size());

        tested_game.pickSeenComponent(PlayerColor.GREEN, 0);
        assertEquals(0, tested_game.getSeen_components().size()); //dato che l'ho preso, temporaneamente dovrebbe essere vuoto
        tested_game.discardComponent(PlayerColor.GREEN);
        assertEquals(1, tested_game.getSeen_components().size()); //ora che l'ho scartato di nuovo dovrebbe tornare a 1
        assertEquals(148, tested_game.getSecret_components().size());

        assertThrows(HandEmptyExc.class, ()-> tested_game.discardComponent(PlayerColor.GREEN)); //dovrebbe lanciarmi eccezione siccome la mano è vuota
    }

    @Test
    public void test_setDecks() throws IOException {
        tested_game.setState(State.SET_UP);
        tested_game.addPlayer("nonPesca", PlayerColor.BLUE);
        tested_game.addPlayer("Leader", PlayerColor.GREEN);
        tested_game.addPlayer("Follower", PlayerColor.RED);

        tested_game.getPlayerFromColor(PlayerColor.GREEN).setPosition(1); //ora Leader dovrebbe essere il primo in posizione, quindi dovrebbe poter pescare se ordinata active_players
        tested_game.getPlayerFromColor(PlayerColor.BLUE).setPosition(2);
        tested_game.getPlayerFromColor(PlayerColor.RED).setPosition(3);

        assertThrows(IllegalStateException.class, ()-> tested_game.shufflePlayDeck());

        tested_game.setState(State.PREPARING_FLIGHT);

        //corretto con gli InputStream
        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Card.json")) {
            assertNotNull(jsonStream, "File JSON non trovato!");
            tested_game.setDecks(jsonStream);
            assertFalse(tested_game.getFlightboard().getPlayDeck().isEmpty());
        }

        Deque<Card> initialDeck= tested_game.getFlightboard().getPlayDeck();
        Deque<Card> deckCopy = new ArrayDeque<>(initialDeck);
        int initialSize = initialDeck.size();

        tested_game.shufflePlayDeck();

        Deque<Card> shuffledDeck = tested_game.getFlightboard().getPlayDeck();

        //sto controllando che sia solo mischiato e non "modificato"
        assertEquals(initialSize, shuffledDeck.size()); // Controlla la dimensione
        assertNotEquals(deckCopy, shuffledDeck); // Controlla che l'ordine sia cambiato
        assertTrue(shuffledDeck.containsAll(deckCopy)); //controlla che gli elementi siano gli stessi (anche se in ordine diverso)

        assertThrows(InvalidStateExc.class, ()->tested_game.drawCard(PlayerColor.GREEN));

        tested_game.setState(State.FLIGHT);
        assertThrows(IllegalArgumentException.class, ()-> tested_game.drawCard(PlayerColor.GREEN)); //in teoria ora l'ordine è ancora nonPesca, Leader, Follower

        tested_game.orderActivePlayers();
        tested_game.drawCard(PlayerColor.GREEN);

    }

    @Test
    public void test_handleLoss(){
        tested_game.addPlayer("loser", PlayerColor.GREEN);
        tested_game.addPlayer("random", PlayerColor.BLUE);
        tested_game.addPlayer("last", PlayerColor.RED);
        tested_game.setState(State.ASSEMBLING);
        tested_game.placeRocket(PlayerColor.GREEN, 1);
        tested_game.placeRocket(PlayerColor.BLUE, 2);
        tested_game.placeRocket(PlayerColor.RED, 4);


        ArrayList<Rocket> oldBoard = tested_game.getFlightboard().getBoard_track();

        assertNotNull(oldBoard.get(4)); //posizione del verde
        assertNotNull(oldBoard.get(2)); //posizione del blue
        assertNotNull(oldBoard.get(0)); //posizione del rosso

        for (int i = 0; i < oldBoard.size(); i++) {
            if (i != 0 && i != 2 && i != 4) {
                assertNull(oldBoard.get(i), "La posizione " + i + " dovrebbe essere vuota");
            }
        }

        assertEquals(3, tested_game.getActive_players().size());
        tested_game.handleLoss(PlayerColor.GREEN);

        ArrayList<Rocket> updatedBoard = tested_game.getFlightboard().getBoard_track();

        assertNotNull(updatedBoard.get(2)); //posizione del blue
        assertNotNull(updatedBoard.get(0)); //posizione del rosso

        for (int i = 0; i < updatedBoard.size(); i++) {
            if (i != 0 && i != 2) {
                assertNull(updatedBoard.get(i), "La posizione " + i + " dovrebbe essere vuota");
            }
        }

        assertEquals(2,tested_game.getActive_players().size());
    }

    @Test
    public void test_checkInputPlayer(){
        tested_game.addPlayer("attivo", PlayerColor.GREEN);
        tested_game.addPlayer("non_attivo", PlayerColor.BLUE);
        tested_game.removeActivePlayer("non_attivo");

        assertThrows(IllegalArgumentException.class, ()->tested_game.checkInputPlayer(PlayerColor.RED)); //un player non esistente
        assertThrows(IllegalArgumentException.class, ()->tested_game.checkInputPlayer(PlayerColor.BLUE)); //un player non attivo
    }

    @Test
    public void test_flipHourglass(){
        tested_game.addPlayer("attivo", PlayerColor.GREEN);
        assertThrows(InvalidStateExc.class, ()-> tested_game.flipHourGlass(PlayerColor.GREEN));
        tested_game.setState(State.ASSEMBLING);
        assertThrows(CannotFlipHourglassExc.class, ()-> tested_game.flipHourGlass(PlayerColor.GREEN));

        tested_game.getPlayerFromColor(PlayerColor.GREEN).setShipReady(true);
        tested_game.flipHourGlass(PlayerColor.GREEN);
        assertThrows(CannotFlipHourglassExc.class, ()->tested_game.flipHourGlass(PlayerColor.GREEN));
    }

    @Test
    public void placeRocket(){
        tested_game.addPlayer("GokuForPresident", PlayerColor.GREEN);
        assertThrows(InvalidStateExc.class, ()-> tested_game.placeRocket(PlayerColor.GREEN,1));
        tested_game.getPlayerFromColor(PlayerColor.GREEN).setShipReady(true);
        tested_game.setState(State.ASSEMBLING);
        assertThrows(AlreadyFinishedExc.class, ()-> tested_game.placeRocket(PlayerColor.GREEN,1));
    }

    @Test
    void test_destroyComponent() throws IOException {
        //corretto con gli input stream
        try (InputStream jsonStream = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Card.json")) {
            assertNotNull(jsonStream, "File JSON non trovato!");
            shipTest_Game.setDecks(jsonStream);
            assertFalse(shipTest_Game.getFlightboard().getPlayDeck().isEmpty());
        }

        shipTest_Game.setState(State.PREPARING_FLIGHT);
        shipTest_Game.shufflePlayDeck();

        shipTest_Game.setState(State.FLIGHT);
        shipTest_Game.drawCard(PlayerColor.GREEN);

        shipTest_Game.setState(State.ASSEMBLING);
        shipTest_Game.updatePreviousState();
        shipTest_Game.setState(State.VALIDATION);

        //assertFalse(player1.isValidShip());  these were needed only if this test is ran isolated, if you run whole FirstFlightTest class it doesn't
        //player1.destroyComponent(1,2);
        //player1.destroyComponent(3,2);
        //player1.destroyComponent(4,4);

        assertFalse(player1.isValidShip());
        shipTest_Game.destroyComponent(PlayerColor.GREEN,3,1);
        assertTrue(player1.isValidShip());
    }
}
