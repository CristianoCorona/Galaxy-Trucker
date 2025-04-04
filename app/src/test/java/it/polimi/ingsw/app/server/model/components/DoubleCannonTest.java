package it.polimi.ingsw.app.server.model.components;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;

public class DoubleCannonTest{
    private Component dcannon;
    private Connector connector;

    @BeforeEach
    void setUp(){
        connector = new SmoothSide();
        dcannon = new DoubleCannon(connector, connector, connector, connector);
    }

    @Test
    void testShouldSetStrenghtToTwo(){ //name!!
        try{
            dcannon.setPrimaryInfo(dcannon.orientation.ordinal());
        }
        catch(NoMoreSpaceExc e){};
        assertEquals(20, dcannon.getPrimaryInfo());
}

    @ParameterizedTest
    @ValueSource (ints = {1, 2, 3})
    void test(int nrotations){
       for (int i=0; i<nrotations; i++){
           dcannon.rightRotate();
       }
       try{
           dcannon.setPrimaryInfo(dcannon.orientation.ordinal());
       }
       catch(NoMoreSpaceExc e){};
       assertEquals(10, dcannon.getPrimaryInfo());      
    }
}
