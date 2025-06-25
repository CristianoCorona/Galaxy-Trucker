package it.polimi.ingsw.app.server.model.components;

import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.app.server.exceptions.MethodNotFoundExc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import java.util.Optional;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;

public class CargoHoldTest{
    private Component cargo;
    private Connector connector;
    private int max = 3;

    @BeforeEach
    void setUp(){
        connector = new SmoothSide();
        cargo = new CargoHold(connector, connector, connector, connector, max);
    }

    @Test
    void testShouldTryInsertingRedButFail(){
        assertThrows(IllegalArgumentException.class, ()-> cargo.setPrimaryInfo(GoodsType.RED.ordinal()));
    }

    @ParameterizedTest
    @EnumSource(value = GoodsType.class, names = {"BLUE", "GREEN", "YELLOW"})
    void testShouldInsertGoodsInFirstSpace(GoodsType type){
        try{
            cargo.setPrimaryInfo(type.ordinal());
        }
        catch(NoMoreSpaceExc e){};
        assertEquals(type, cargo.getCargoArray().get(0).get());
    }

    @Test
    void testShouldTryToInsertInFullArrayButFail(){
        for(int i=0; i<max; i++){
            try{
                cargo.setPrimaryInfo(GoodsType.YELLOW.ordinal());
            }
            catch(NoMoreSpaceExc e){};
        }
        assertThrows(NoMoreSpaceExc.class, ()-> cargo.setPrimaryInfo(GoodsType.YELLOW.ordinal()));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void testShouldInsertGoodInFirstEmptySlot(int iter){
        for(int i=0; i<iter; i++){
            try{
                cargo.setPrimaryInfo(GoodsType.YELLOW.ordinal());
            }
            catch(NoMoreSpaceExc e){};
        }
        assertDoesNotThrow(()-> cargo.setPrimaryInfo(GoodsType.BLUE.ordinal()));
        assertEquals(GoodsType.BLUE, cargo.getCargoArray().get(iter).get());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 5})
    void testWithInvalidArgumentShouldThrowExc(int index){
        assertThrows(IllegalArgumentException.class, ()-> cargo.removeUnit(index));
        assertThrows(MethodNotFoundExc.class, ()->cargo.getType());
    }

    @Test
    void testShouldTryToRemoveInEmptySlotButFail(){
        assertThrows(NoMoreToRemoveExc.class, ()-> cargo.removeUnit(0));
    }

    @Test
    void testShouldRemoveEveryFullSlotWithSuccess(){
        for(int i=0; i<max; i++){
            try{
                cargo.setPrimaryInfo(GoodsType.YELLOW.ordinal());
            }
            catch(NoMoreSpaceExc e){};
        }
        assertDoesNotThrow(()-> cargo.removeUnit(1));
        assertDoesNotThrow(()-> cargo.removeUnit(0));
        assertDoesNotThrow(()-> cargo.removeUnit(2));

        for(int i=0; i<max; i++){
            assertEquals(Optional.empty(), cargo.getCargoArray().get(i));
        }
    }

    @Test
    void testShouldSellAllGoods(){
        try{
            cargo.setPrimaryInfo(GoodsType.BLUE.ordinal());
            cargo.setPrimaryInfo(GoodsType.YELLOW.ordinal());
            cargo.setPrimaryInfo(GoodsType.GREEN.ordinal());
        }
        catch(NoMoreSpaceExc e){};

        assertEquals(6, cargo.getPrimaryInfo());
    }
}
