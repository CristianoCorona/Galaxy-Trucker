package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.*;

public class CabinTest{
    private Component cabin;
    private Connector connector;

    @BeforeEach
    void setUp(){
        cabin = new Cabin(connector, connector, connector, connector);
    }

    @ParameterizedTest
    @EnumSource(Type.class)
    void testShouldSetCabinBasedOnTheType(it.polimi.ingsw.app.server.model.components.Type type){
        try{
            cabin.setPrimaryInfo(type.ordinal());
        }
        catch(NoMoreSpaceExc e){};
        assertEquals(type.ordinal(), cabin.getType().ordinal());
        if (type == Type.HUMAN)
            assertEquals(2, cabin.getPrimaryInfo());
        else
            assertEquals(1, cabin.getPrimaryInfo());
    }

    @Test
    void testShouldTryToRemoveButTrowExc(){
        try{
            cabin.setPrimaryInfo(Type.HUMAN.ordinal());
        } 
        catch(NoMoreSpaceExc e){};
        assertThrows(NoMoreToRemoveExc.class, ()->cabin.removeUnit(4));
        assertThrows(MethodNotFoundExc.class, ()->cabin.getCargoArray());
    }
    @Test
    void testShouldRemoveCrewmates(){
        try{
            cabin.setPrimaryInfo(Type.HUMAN.ordinal());
        } 
        catch(NoMoreSpaceExc e){};
        assertDoesNotThrow(()->cabin.removeUnit(2));
        assertEquals(0, cabin.getPrimaryInfo());
    }
}
