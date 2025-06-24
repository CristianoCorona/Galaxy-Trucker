package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.MethodNotFoundExc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.*;

public class EngineTest{
    private Component engine;
    private Component aux;
    private Connector connector;
    private Ship ship;

    @BeforeEach
    void setUp(){
        connector = new SmoothSide();
        engine = new Engine(connector, connector, connector, connector);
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

    @Test
    void testWithRotatedEngineShouldFail(){
        engine.rightRotate();
        ship.weldComponent(engine, 2, 1);
        assertFalse(engine.checkLegal(ship));
    }

    @Test
    void testWithComponentUnderShouldFail(){
        ship.weldComponent(engine, 2, 1);
        ship.weldComponent(aux, 3, 1);
        assertFalse(engine.checkLegal(ship));
    }

    @Test
    void testWithEngineOnEdgeShouldFail(){
        engine.rightRotate();
        engine.rightRotate();
        ship.weldComponent(engine, 4, 2);
        assertFalse(engine.checkLegal(ship));
    }

    @Test
    void testShouldCheckEngineWithSuccess(){
        engine.rightRotate();
        engine.rightRotate();
        ship.weldComponent(engine, 2, 1);
        assertFalse(engine.checkLegal(ship));
    }

    @Test
    void test_MethodNotFound(){
        assertThrows(MethodNotFoundExc.class, ()->engine.removeUnit(1));
    }
}
