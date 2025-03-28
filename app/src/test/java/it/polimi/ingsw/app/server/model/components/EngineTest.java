package it.polimi.ingsw.app.server.model.components;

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
        ship = new Ship(constraints, 2, 3);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 4})
    void testWithRotatedEngineShouldFail(int iter){
        for(int i=0; i<iter; i++)
            engine.rightRotate();
        ship.weldComponent(engine, 2, 1);
        assertEquals(false, engine.checkLegal(ship));
    }

    @Test
    void testWithComponentUnderShouldFail(){
        ship.weldComponent(engine, 2, 1);
        ship.weldComponent(aux, 3, 1);
        assertEquals(false, engine.checkLegal(ship));
    }

    @Test
    void testWithEngineOnEdgeShouldSucceed(){
        engine.rightRotate();
        engine.rightRotate();
        ship.weldComponent(engine, 2, 4);
        assertEquals(true, engine.checkLegal(ship));
    }

    @Test
    void testShouldCheckEngineWithSuccess(){
        engine.rightRotate();
        engine.rightRotate();
        ship.weldComponent(engine, 2, 1);
        assertEquals(true, engine.checkLegal(ship));
    }
}
