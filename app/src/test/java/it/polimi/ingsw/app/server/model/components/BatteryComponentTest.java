package it.polimi.ingsw.app.server.model.components;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class BatteryComponentTest {
    private Component battery;
    private static final UniversalPipe connection = new UniversalPipe("UniversalPipe");

    @BeforeEach
    void setUp() {
        battery = new BatteryComponent(Orientation.NORTH, connection, connection, connection, connection, "BatteryComponent", 3 );
    }

    //removal of one battery going from 3 to 2
    @Test
    void test_should_remove_one_battery(){
        battery.useBattery();
        assertEquals(2,battery.getCurrentBatteries(), "Should have 2 batteries");
    }

    //trying to remove battery when already at zero
    @Test
    void test_remove_battery_from_zero(){
        battery.useBattery();  // 3 -> 2
        battery.useBattery();  // 2 -> 1
        battery.useBattery();  // 1 -> 0

        //throws exception when trying to remove from an empty battery component
        assertThrows(IllegalStateException.class, () -> battery.useBattery(),
                "Should throw IllegalStateException at 0 batteries");
    }


}