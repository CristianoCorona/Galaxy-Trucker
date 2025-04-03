package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;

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
