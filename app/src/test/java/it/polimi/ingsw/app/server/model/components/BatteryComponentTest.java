package it.polimi.ingsw.app.server.model.components;

import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.app.server.exceptions.MethodNotFoundExc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;

public class BatteryComponentTest{
    private Component batt;
    private Connector connector = new SmoothSide();

    @ParameterizedTest
    @CsvSource({
    "0, 1",
    "2, 3"})
    void testShouldTryToRemoveBatteriesButThrowExc(int current, int toremove){
        batt = new BatteryComponent(connector ,connector, connector, connector, current);
        assertThrows(NoMoreToRemoveExc.class, ()->batt.removeUnit(toremove));
    }
    @Test
    void testShouldRemoveBatteries(){
        batt = new BatteryComponent(connector, connector, connector, connector, 3);
        assertDoesNotThrow(()->batt.removeUnit(1));
        assertEquals(2, batt.getPrimaryInfo());
    }

    @Test
    void test_ShouldNotSetPrimaryInfo(){
        batt = new BatteryComponent(connector,connector, connector, connector, 3);
        assertThrows(MethodNotFoundExc.class, ()-> batt.setPrimaryInfo(1));
    }
}
