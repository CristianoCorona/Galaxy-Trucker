package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;

import it.polimi.ingsw.app.server.exceptions.OutOfBoundsExc;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.Ship;

public class ComponentTest{
    private Component comp;
    private Connector universal;
    private Connector smooth;
    private Connector one;
    private Connector two;
    private Component aux;
    private Ship ship;

    @BeforeEach
    void setUp(){
        universal = new UniversalPipe();
        smooth = new SmoothSide();
        one = new OnePipe();
        two = new TwoPipe();
            boolean[][] constraints = {
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},  
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true} 
            };
            ship = new Ship(constraints);
    }

    @Nested
    public class ComponentNeighborTest{
        @BeforeEach
        void setUp(){
            comp = new StructuralModule(smooth, smooth, smooth, smooth);
            aux = new StructuralModule(smooth, smooth, smooth, smooth);
        }

        @ParameterizedTest
        @EnumSource(it.polimi.ingsw.app.server.model.components.Orientation.class)
        void testShouldThrowOutOfBoundsOnUpLeftCorner(Orientation toget){
            switch (toget) {
                case Orientation.NORTH:
                    ship.weldComponent(comp, 0, 0);
                    break;
                case Orientation.WEST:
                    ship.weldComponent(comp, 0, 0);
                    break;
                case Orientation.SOUTH:
                    ship.weldComponent(comp, 4, 6);
                    break;
                default:
                    ship.weldComponent(comp, 4, 6);
                    break;
            }
            assertThrows(OutOfBoundsExc.class, ()-> comp.getNeighbor(ship, toget));
        }

        @ParameterizedTest
        @EnumSource(it.polimi.ingsw.app.server.model.components.Orientation.class)
        void testShouldReturnEmpty(Orientation toget){
            ship.weldComponent(comp, 1, 1);
            boolean result = comp.getNeighbor(ship, toget).isEmpty();
            assertEquals(true, result);
        }

        @ParameterizedTest
        @EnumSource(it.polimi.ingsw.app.server.model.components.Orientation.class)
        void testShouldReturnNeighbor(Orientation toget){
            ship.weldComponent(comp, 1, 1);
            switch (toget) {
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
            boolean result = aux.equals(comp.getNeighbor(ship, toget).get());
            assertEquals(true, result);
        }
    }

    @Nested
    public class ComponentLegalityTest{
        @Test
        void testShouldReturnTrueWithIsland(){
            comp = new StructuralModule(smooth, smooth, smooth, smooth);
            ship.weldComponent(comp, 1, 1);
            boolean result = comp.checkLegal(ship);
            assertEquals(true, result);
        }

        @Test
        void testShouldReturnTrueWithALegalConnection(){
            aux = new StructuralModule(one, one, one, one);
            comp = new StructuralModule(one, one, one, one);
            ship.weldComponent(comp, 1, 1);
            ship.weldComponent(aux, 0, 1);
            boolean result = comp.checkLegal(ship);
            assertEquals(true, result);
        }

        @Test
        void testShouldReturnFalseWithIllegalConnection(){
            aux = new StructuralModule(one, one, one, one);
            comp = new StructuralModule(two, two, two, two);
            ship.weldComponent(comp, 1, 1);
            ship.weldComponent(aux, 0, 1);
            boolean result = comp.checkLegal(ship);
            assertEquals(false, result);
        }
    }

    @Nested
    public class ComponentExposedConnectorsTest{
        @Test
        void testShouldReturnZeroFromSmoothIslandComponent(){
            comp = new StructuralModule(smooth, smooth, smooth, smooth);
            ship.weldComponent(comp, 1, 1);
            assertEquals(0, comp.countExposedConnectors(ship));
        }

        void testShouldReturnFourFromNotSmoothIslandComponent(){
            comp = new StructuralModule(one, one, one, one);
            ship.weldComponent(comp, 1, 1);
            assertEquals(4, comp.countExposedConnectors(ship));
        }

        void testShouldReturnThreeFromConnectedComponent(){
            aux = new StructuralModule(one, one, one, one);
            comp = new StructuralModule(one, one, one, one);
            ship.weldComponent(comp, 1, 1);
            ship.weldComponent(aux, 0, 1);
            assertEquals(3, comp.countExposedConnectors(ship));
        }

        void testShouldReturnTwoFromConnectedComponentWithSmooth(){
            aux = new StructuralModule(one, one, one, one);
            comp = new StructuralModule(one, one, one, smooth);
            ship.weldComponent(comp, 1, 1);
            ship.weldComponent(aux, 0, 1);
            assertEquals(2, comp.countExposedConnectors(ship));
        }
    }

    @Nested
    public class ComponentIsConnectedTest{
        @BeforeEach
        void setUp(){
            comp = new StructuralModule(smooth, smooth, one, one);
            comp.rightRotate();
            ship.weldComponent(comp, 0, 0);
        }

        @ParameterizedTest
        @EnumSource(value = it.polimi.ingsw.app.server.model.components.Orientation.class, names = {"NORTH", "EAST"})
        void testShouldReturnFalseWithSmoothSides(Orientation orientation){
            boolean result = comp.isConnected(orientation);
            assertEquals(false, result);
        }
        
        @ParameterizedTest
        @EnumSource(value = it.polimi.ingsw.app.server.model.components.Orientation.class, names = {"SOUTH", "WEST"})
        void testShouldReturnTrueWithoutSmoothSide(Orientation orientation){
            boolean result = comp.isConnected(orientation);
            assertEquals(true, result);
        }
    }
}
