package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.provider.EnumSource;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.OutOfBoundsExc;
import it.polimi.ingsw.app.server.model.player.Ship;

public class CannonTest{
    private Component cannon;
    private Component aux;
    private Connector connector;
    private Ship ship;

    @BeforeEach
    void setUp(){
        connector = new SmoothSide();
        cannon = new Cannon(connector, connector, connector, connector);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void testShouldSetStrenghtToHalfRx(int iter){
        for(int i=0; i<iter; i++)
            cannon.rightRotate();
        assertEquals(5, cannon.getPrimaryInfo());
    }
    @Test
    void testShouldSetStrenghtToOneRx(){
        for(int i=0; i<4; i++)
            cannon.rightRotate();
        assertEquals(10, cannon.getPrimaryInfo());
    }

    @Nested
    public class CannonTestCheckLega{
        @BeforeEach
        void setUp(){
            aux = new StructuralModule(connector, connector, connector, connector);
            boolean[][] constraints = {
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},  
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true} 
            };
            ship = new Ship(constraints);
        }

        @ParameterizedTest
        @EnumSource(value = it.polimi.ingsw.app.server.model.components.Orientation.class)
        void testWithComponentInFrontShouldFail(Orientation orientation){
            for(int i=0; i<orientation.ordinal(); i++)
                cannon.leftRotate(); 
            ship.weldComponent(cannon, 1, 1);
            switch(orientation){
                case Orientation.NORTH:
                    ship.weldComponent(aux, 0, 1);
                    break;
                case Orientation.WEST:
                    ship.weldComponent(aux, 1, 0);
                    break;
                case Orientation.SOUTH:
                    ship.weldComponent(aux, 2, 1);
                    break;
                default:
                    ship.weldComponent(aux, 1, 2);
                    break;
            }
            boolean result = cannon.checkLegal(ship);
            assertEquals(false, result);        
        }

        @ParameterizedTest
        @EnumSource(value = it.polimi.ingsw.app.server.model.components.Orientation.class)
        void testAtEdgesShouldThrowOutOfBounds(Orientation orientation){
            for(int i=0; i<orientation.ordinal(); i++)
                cannon.leftRotate();
            switch(orientation){
                case Orientation.NORTH:
                    ship.weldComponent(cannon, 0, 0);
                    break;
                case Orientation.EAST:
                    ship.weldComponent(cannon, 0, 0);
                    break;
                case Orientation.SOUTH:
                    ship.weldComponent(cannon, 4, 6);
                    break;
                default:
                    ship.weldComponent(cannon, 4, 6);
                    break;
            }
            assertDoesNotThrow(()-> cannon.checkLegal(ship));
        }
    }
}
