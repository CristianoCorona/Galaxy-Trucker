package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class SpecialCargoHoldTest {

    private Component specialCargo;
    private static final UniversalPipe connection = new UniversalPipe("UniversalPipe");

    @BeforeEach
    void setUp() {
        specialCargo = new SpecialCargoHold(Orientation.NORTH, connection, connection, connection, connection, "SpecialCargoHold", 2);
    }


    @Test
    void testAddCargoRed() {
        specialCargo.addCargo(GoodsType.RED);
        GoodsType[] cargoArray = specialCargo.getCargoArray();
        assertEquals(GoodsType.RED, cargoArray[0], "Should be RED in first cargo");
    }
}

