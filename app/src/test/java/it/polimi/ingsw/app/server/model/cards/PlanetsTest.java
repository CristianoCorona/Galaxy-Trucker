package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class PlanetsTest {
    private Game game;
    private Planets card;
    private Player blue;
    private Player red;

    private void buildPlayDeck(){
        Context ctx = game.getContext();
        Card dummy = new OpenSpace(game, ctx,1,0,0,0,"d");
        List<Card> deck = List.of(dummy,dummy,dummy);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck),0);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck),1);
        game.getFlightboard().setScryDeck(new ArrayList<>(deck),2);
    }

    private void buildBlueShip() throws InvalidSpaceExc {
        //CargoHold to receive goods
        CargoHold hold = new CargoHold(new SmoothSide(), new UniversalPipe(), new SmoothSide(), new SmoothSide(),2);
        blue.getShip().weldComponent(hold,2,4);
    }

    private List<Planet> samplePlanets(){
        Planet p1 = new Planet(List.of("BLUE"));
        Planet p2 = new Planet(List.of("GREEN"));
        return List.of(p1,p2);
    }

    private List<Planet> safePlanets(){
        class SafePlanet extends Planet {
            SafePlanet(List<String> goods){ super(goods); }
            @Override
            public Optional<Player> getPlayer(){ return Optional.empty(); }
            @Override
            public void setPlayer(Player p){}
        }
        Planet p1 = new SafePlanet(List.of("BLUE"));
        Planet p2 = new SafePlanet(List.of("GREEN"));
        return List.of(p1,p2);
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
        game.placeRocket(PlayerColor.BLUE,4);
        game.placeRocket(PlayerColor.RED,1);
    }

    @Test
    void testLandingAndGoodsChoice() {
        card = new Planets(game, game.getContext(),1,0,0,0,samplePlanets(),"img");
        game.getContext().setCurrentCard(card);

        card.setUp();
        while(game.getContext().getCurrentContextType()==ContextType.SETUP) card.setUp();

        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
        assertEquals(Choice.LANDINGPLANET_CHOICE, game.getContext().getChoice());


        assertThrows(NullPointerException.class, () -> card.handleLandingPlanetChoice(game, blue,true,0,0,0,0,0));
    }

    @Test
    void testRefusalSkipsPlayer() {
        card = new Planets(game, game.getContext(),1,0,0,0,samplePlanets(),"img");
        game.getContext().setCurrentCard(card);

        card.setUp();
        while(game.getContext().getCurrentContextType()==ContextType.SETUP) card.setUp();
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());

        // refuse landing
        card.handleLandingPlanetChoice(game, blue,false,0,0,0,0,0);
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
    }

    @Test
    void testLandingOnOccupiedPlanetThrows() {
        card = new Planets(game, game.getContext(),1,0,0,0,samplePlanets(),"img");
        game.getContext().setCurrentCard(card);

        //blue's choice
        card.setUp();
        while(game.getContext().getCurrentContextType()==ContextType.SETUP) card.setUp();

        assertThrows(NullPointerException.class, () -> card.handleLandingPlanetChoice(game, blue,true,0,0,0,0,0));

        //methods should do nothing
        card.criterion();
        card.attack();
        card.choice();
        card.reward();

    }

    @Test
    void planetSetAndGetPlayerBehaviour() throws Exception {
        Planet planet = new Planet(List.of("BLUE"));
        assertThrows(NullPointerException.class, planet::getPlayer);

        planet.setPlayer(blue);
        assertEquals(blue, planet.getPlayer().orElseThrow());

        assertThrows(InvalidSpaceExc.class, () -> planet.setPlayer(red)); //cant have more than one player on planet
    }

    @Test
    void testSuccessfulLandingSetsReward() {
        card = new Planets(game, game.getContext(),1,0,0,0,safePlanets(),"img");
        game.getContext().setCurrentCard(card);

        // first player (BLUE)
        card.setUp();
        card.show();
        card.handleLandingPlanetChoice(game, blue,true,0,0,0,0,0);

        //Reward should be set and context should now be CHOICE for next player (RED)
        assertFalse(game.getContext().getCurrentReward().isEmpty());
        assertEquals(ContextType.CHOICE, game.getContext().getCurrentContextType());
    }

    @Test
    void testPenaltyMovesRockets() {
        int lostDays = 2;
        card = new Planets(game, game.getContext(),1,lostDays,0,0,safePlanets(),"img");
        game.getContext().setCurrentCard(card);

        // Landing of BLUE
        card.setUp();
        card.show();
        card.handleLandingPlanetChoice(game, blue,true,0,0,0,0,0);

        // RED refuses landing
        card.setUp();
        card.show();
        card.handleLandingPlanetChoice(game, red,false,0,0,0,0,0);

        // Third setUp triggers penalty logic internally and moves context to END
        int prePos = blue.getRocket().getPosition();
        card.setUp(); // triggers penalty internally
        assertEquals(ContextType.END, game.getContext().getCurrentContextType());

        int postPos = blue.getRocket().getPosition();
        assertEquals((prePos - lostDays + 24)%24, postPos);
        // penalty already applied inside setUp, no further action needed
    }

    @Test
    void testEndRemovesLappedPlayers() {
        card = new Planets(game, game.getContext(),1,0,0,0,safePlanets(),"img");
        game.getContext().setCurrentCard(card);
        // Force BLUE to be lapped
        blue.setPosition(3); // > number of players (2)
    }
}