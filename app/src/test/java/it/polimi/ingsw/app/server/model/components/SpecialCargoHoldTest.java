package it.polimi.ingsw.app.server.model.components;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;

public class SpecialCargoHoldTest{
    private Component s_cargo;
    private Connector connector;

    @BeforeEach
    void setUp(){
        int max = 3;
        connector = new SmoothSide();
        s_cargo = new SpecialCargoHold(connector, connector, connector, connector, max);
    }

    @ParameterizedTest
    @EnumSource(GoodsType.class)
    void testShouldPlaceGoodCorrectly(GoodsType type){
        try{
            s_cargo.setPrimaryInfo(type.ordinal());
        }
        catch(NoMoreSpaceExc e){};
        assertEquals(type, s_cargo.getCargoArray().get(0).get());
    }

    @Test
    void testShouldTryToPlaceGoodButNoSpaceExc(){
        assertDoesNotThrow(()-> s_cargo.setPrimaryInfo(GoodsType.RED.ordinal()));
        assertDoesNotThrow(()-> s_cargo.setPrimaryInfo(GoodsType.RED.ordinal()));
        assertDoesNotThrow(()-> s_cargo.setPrimaryInfo(GoodsType.RED.ordinal()));

        assertThrows(NoMoreSpaceExc.class, ()-> s_cargo.setPrimaryInfo(GoodsType.RED.ordinal()));
    }

    @ParameterizedTest
    @ValueSource(ints={1,2})
    void testShouldInsertGoodInFirstPossiblePosition(int n_iter){
        for(int i=0; i < n_iter; i++){
            try{
                s_cargo.setPrimaryInfo(GoodsType.RED.ordinal());
            }
            catch(NoMoreSpaceExc e){};
        }
        try{
            s_cargo.setPrimaryInfo(GoodsType.RED.ordinal());
        }
        catch(NoMoreSpaceExc e){};
        assertEquals(GoodsType.RED, s_cargo.getCargoArray().get(n_iter).get());
    }
}
