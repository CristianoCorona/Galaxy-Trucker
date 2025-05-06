package it.polimi.ingsw.app.server.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
//import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.model.player.Rocket;
import it.polimi.ingsw.app.server.model.player.Ship;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class FlightBoardTest {
    private final static int tracksize=24; //18 for FirstFlight
    private final static int[] startingPosition={0,1,3,6};//{0,1,2,4} for FirstFlight
    private static FlightBoard flightboard = new FlightBoard(tracksize, startingPosition);
    private final boolean[][] constraints = {{false,false,false,true,false,false,false}, //First flight board
            {false,false,true,true,true,false,false},
            {false,true,true,true,true,true,false},
            {false,true,true,true,true,true,false},
            {false,true,true,false,true,true,false}};

    @BeforeEach
    public void setUp() {
        flightboard = new FlightBoard(tracksize, startingPosition);
    }

    /*@BeforeAll
    public static void setUpDecks(){
        File jsonfile = new File("src/it/polimi/ingsw/app/resources/it-polimi.ingsw.app.json.Card.json");
        ObjectMapper mapper = new ObjectMapper();
        ArrayList<Card> lvl1 = new ArrayList<>();
        ArrayList<Card> lvl2 = new ArrayList<>();

        try {
            JsonNode aux = mapper.readTree(jsonfile);

            if (aux.isArray()){
                for (JsonNode node : aux){
                    JsonNode levelNode = node.get("level");
                    int level = levelNode.asInt();
                    Card card = mapper.treeToValue(node, Card.class);
                    if (level == 1)
                        lvl1.add(card);
                    else if (level == 2)
                        lvl2.add(card);
                }
            }
        }
        catch (IOException e) {
            throw new RuntimeException("Error deserializing json file", e);
        }

        Collections.shuffle(lvl1);
        Collections.shuffle(lvl2);

        ArrayList<Card> scrydeck = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            scrydeck.add(lvl1.get(0));
            lvl1.remove(0);

            scrydeck.add(lvl2.get(0));
            lvl2.remove(0);
            scrydeck.add(lvl2.get(0));
            lvl2.remove(0);

            flightboard.setScryDeck(scrydeck, index);
        }

        ArrayDeque<Card> playdeck = new ArrayDeque<>();
        playdeck.add(lvl1.get(0));
        lvl1.remove(0);

        playdeck.add(lvl2.get(0));
        lvl2.remove(0);
        playdeck.add(lvl2.get(0));
        lvl2.remove(0);

        flightboard.setPlayDeck(playdeck);
    }*/

    @Test
    public void testShouldPlaceRocket(){
        Player player1 = new Player(PlayerColor.BLUE,"Hamasss",constraints);
        flightboard.placeRocket(1,player1.getRocket());
        //State: player1
        assertEquals(player1.getRocket(), flightboard.getBoard_track().get(startingPosition[3]));
        assertEquals(1,player1.getPosition()); //player1 should consider himself first

        Player player4 = new Player(PlayerColor.GREEN,"Chris",constraints);
        flightboard.placeRocket(4,player4.getRocket());
        //State: player4 - - player1
        assertEquals(player4.getRocket(), flightboard.getBoard_track().get(startingPosition[0]));
        assertEquals(1,player1.getPosition()); //player1 should consider himself first
        assertEquals(2,player4.getPosition()); //player4 should consider himself second, even if he is in the 4th slot!

        Player player3 = new Player(PlayerColor.RED, "Lori",constraints);
        flightboard.placeRocket(3,player3.getRocket());
        //State: player4 player3 - player1
        assertEquals(player3.getRocket(), flightboard.getBoard_track().get(startingPosition[1]));
        assertEquals(1,player1.getPosition()); //player1 should consider himself first
        assertEquals(3,player4.getPosition()); //player4 should consider himself third now
        assertEquals(2,player3.getPosition()); //player3 should consider himself second, even if he is in the 3rd slotPlayerColor.,"",constraints

        Player player2 = new Player(PlayerColor.YELLOW,"Tia",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        //State: player4 player3 player2 player1
        assertEquals(player4.getRocket(), flightboard.getBoard_track().get(startingPosition[0]));
        //recheck previously placed rockets
        assertEquals(player1.getRocket(), flightboard.getBoard_track().get(startingPosition[3]));
        assertEquals(player2.getRocket(), flightboard.getBoard_track().get(startingPosition[2]));
        assertEquals(player3.getRocket(), flightboard.getBoard_track().get(startingPosition[1]));
        //Position should now be intuitive
        assertEquals(1,player1.getPosition());
        assertEquals(2,player2.getPosition());
        assertEquals(3,player3.getPosition());
        assertEquals(4,player4.getPosition());
    }

    @Test
    public void testShouldNotPlaceRocket(){
        //Invalid indexes
        Player player = new Player(PlayerColor.RED,"Fede",constraints);
        flightboard.placeRocket(0,player.getRocket());
        assertThrows(IllegalArgumentException.class, () -> {});

        flightboard.placeRocket(5,player.getRocket());
        assertThrows(IllegalArgumentException.class, () -> {});

        //Occupied position
        flightboard.placeRocket(1,player.getRocket());
        Player dummyPlayer = new Player(PlayerColor.BLUE,"Chris",constraints);
        flightboard.placeRocket(1,dummyPlayer.getRocket());
        assertThrows(InvalidSpaceExc.class, () -> {});
    }

    @Test
    public void testShouldRemoveRocket(){
        //placing rocket
        Player player = new Player(PlayerColor.BLUE,"Chris",constraints);
        flightboard.placeRocket(1,player.getRocket());
        //removing rocket
        flightboard.removeFromBoard(startingPosition[3]);
        assertNull(flightboard.getBoard_track().get(startingPosition[3])); //position should be free
        //It should be possible to place back anything
        flightboard.placeRocket(1,player.getRocket());
        assertEquals(player.getRocket(), flightboard.getBoard_track().get(startingPosition[3]));
        //Position after remove should update
        Player player2 = new Player(PlayerColor.RED,"Hamas",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        flightboard.removeFromBoard(player.getRocket().getPosition());
        assertEquals(1,player2.getPosition()); //Player2 should now be 1st
    }

    @Test
    public void testShouldNotRemoveRocket(){
        assertThrows(EmptyExc.class, ()->{flightboard.removeFromBoard(startingPosition[0]);});
    }
    @Test
    public void testShouldStepForwardAndOvertake(){
        //Setup: Player3 X Player2 X X Player1
        Player player1 = new Player(PlayerColor.BLUE,"Hamasss",constraints);
        flightboard.placeRocket(1,player1.getRocket());
        Player player2 = new Player(PlayerColor.RED,"Chris",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        Player player3 = new Player(PlayerColor.YELLOW,"Lori",constraints);
        flightboard.placeRocket(3,player3.getRocket());

        //1st step
        flightboard.moveForward(1,player3.getRocket());
        //State:  3rd 2nd X X 1st
        assertEquals(3,player3.getPosition());
        assertEquals(player3.getRocket(),flightboard.getBoard_track().get(startingPosition[1]+1)); //player3 should advance one square

        //2nd step: first overtake
        flightboard.moveForward(1,player3.getRocket());
        //State: X Player2 Player3 X X 1st
        assertEquals(2,player3.getPosition()); //we had an overtake
        assertEquals(3,player2.getPosition());
        assertEquals(player3.getRocket(),flightboard.getBoard_track().get(startingPosition[2]+1)); //player3 should be in front of player2
        assertEquals(player2.getRocket(),flightboard.getBoard_track().get(startingPosition[2])); //player2 should stay where he was

        //Player2 overtakes again!
        flightboard.moveForward(1,player2.getRocket());
        //State: X X Player3 Player2 X 1st
        assertEquals(3,player3.getPosition()); //back to the starting order
        assertEquals(2,player2.getPosition());
        assertEquals(player3.getRocket(),flightboard.getBoard_track().get(startingPosition[2]+1)); //player3 should stay where he was
        assertEquals(player2.getRocket(),flightboard.getBoard_track().get(startingPosition[2]+2)); //player2 should be in front of player 3
    }

    @Test
    public void testShouldLongOvertake(){
        //Setup: Player4 Player3 X Player2 X
        Player player2 = new Player(PlayerColor.BLUE,"Hamass",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        Player player3 = new Player(PlayerColor.RED,"Chris",constraints);
        flightboard.placeRocket(3,player3.getRocket());
        Player player4 = new Player(PlayerColor.YELLOW,"Tia",constraints);
        flightboard.placeRocket(4,player4.getRocket());

        //Player4 advances 2 steps
        flightboard.moveForward(2,player4.getRocket());
        //State: X Player3 X Player2 Player4
        assertEquals(1,player4.getPosition());
        assertEquals(2,player2.getPosition());
        assertEquals(3,player3.getPosition());

        assertEquals(player4.getRocket(),flightboard.getBoard_track().get(startingPosition[2]+1)); //player4 should be in front of player2
        assertEquals(player2.getRocket(),flightboard.getBoard_track().get(startingPosition[2])); //player3 shouldn't move
        assertEquals(player3.getRocket(),flightboard.getBoard_track().get(startingPosition[1])); //player3 shouldn't move
    }

    @Test
    public void testShouldStepBackwardAndUndertake(){
        //Setup: Player3 X Player2 X X Player1
        Player player1 = new Player(PlayerColor.RED,"Hamas",constraints);
        flightboard.placeRocket(1,player1.getRocket());
        Player player2 = new Player(PlayerColor.BLUE,"Chris",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        Player player3 = new Player(PlayerColor.GREEN,"Lori",constraints);
        flightboard.placeRocket(3,player3.getRocket());

        //1st step backward
        flightboard.moveBackward(1,player1.getRocket());
        //State: Player3 X Player2 X Player1 X
        assertEquals(1,player1.getPosition());
        assertEquals(player1.getRocket(),flightboard.getBoard_track().get(startingPosition[3]-1)); //Player1 should be 1 square behind

        //2 mini steps to overtake Player2
        flightboard.moveBackward(1,player1.getRocket());
        flightboard.moveBackward(1,player1.getRocket());
        //State: Player3 Player1 Player2 X X X
        assertEquals(1,player2.getPosition()); //"Undertake :)" (reverse overtake)
        assertEquals(2,player1.getPosition());
        assertEquals(player1.getRocket(),flightboard.getBoard_track().get(startingPosition[1]-1)); //Player1 is behind Player2
        assertEquals(player2.getRocket(),flightboard.getBoard_track().get(startingPosition[1])); //Player2 doesn't move
    }

    @Test
    public void testShouldLongUndertakeAndBackToTail(){
        //Setup: Player4 Player3 X Player2 X
        Player player2 = new Player(PlayerColor.RED,"Hamas",constraints);
        flightboard.placeRocket(2,player2.getRocket());
        Player player3 = new Player(PlayerColor.BLUE,"Chris",constraints);
        flightboard.placeRocket(3,player3.getRocket());
        Player player4 = new Player(PlayerColor.YELLOW,"Tia",constraints);
        flightboard.placeRocket(4,player4.getRocket());

        //Player2 takes 2 steps back
        flightboard.moveBackward(2,player2.getRocket());
        //Setup: Player2 Player4 Player3 X X
        assertEquals(1,player3.getPosition());
        assertEquals(2,player4.getPosition());
        assertEquals(3,player2.getPosition());

        assertEquals(player3.getRocket(),flightboard.getBoard_track().get(startingPosition[1])); //player4 should be in front of player2
        assertEquals(player4.getRocket(),flightboard.getBoard_track().get(startingPosition[0])); //player3 shouldn't move
        assertEquals(player2.getRocket(),flightboard.getBoard_track().getLast());//he should end up at the end of the circular array!
    }

    @Test
    public void testShouldRestartLap(){
        Player player = new Player(PlayerColor.RED,"Chris",constraints);
        flightboard.placeRocket(1,player.getRocket());

        //Takes len step->he should stay basically still
        flightboard.moveForward(tracksize,player.getRocket());
        assertEquals(player.getRocket(), flightboard.getBoard_track().get(startingPosition[3])); //same place where he started
        flightboard.moveForward(tracksize-1,player.getRocket());
        assertEquals(player.getRocket(), flightboard.getBoard_track().get(startingPosition[3]-1)); //just like one step back
    }
}
