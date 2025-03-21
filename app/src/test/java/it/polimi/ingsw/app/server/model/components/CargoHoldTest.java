package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CargoHoldTest{

    private Component cargo;
    private static final UniversalPipe connection = new UniversalPipe("UniversalPipe");


    @BeforeEach
    void setUp() {
        //Initializing
        cargo = new CargoHold(Orientation.NORTH, connection, connection, connection, connection, "CargoHold", 2);
    }

    //test to check if items are added correctly and can't exceed maxCompartments
    @Test
    void test_addCargo() {

        //Adds a Blue item and checks position 0
        cargo.addCargo(GoodsType.BLUE);
        assertEquals(GoodsType.BLUE, cargo.getCargoArray()[0], "First position should have a blue item");

        // Adds a green item and checks position 1
        cargo.addCargo(GoodsType.GREEN);
        assertEquals(GoodsType.GREEN, cargo.getCargoArray()[1], "Second position should have a green item");

        // Tries to add a third item
        assertThrows(IllegalStateException.class, () -> {
            cargo.addCargo(GoodsType.YELLOW);
        }, "Should throw IllegalStateException for a full CargoHold");
    }

    //test to check red items can't be added
    @Test
    void test_addCargoInvalidType() {

        // Tries to add a red item (invalid)
        assertThrows(IllegalArgumentException.class, () -> {
            cargo.addCargo(GoodsType.RED);
        }, "Should throw IllegalArgumentException for red items");
    }

    //test to check if items are correctly removed from specific compartment
    @Test
    void test_removeCargo(){

        //adding items
        cargo.addCargo(GoodsType.BLUE);
        cargo.addCargo(GoodsType.GREEN);

        //removing item from position 0 and then checking if its null
        cargo.removeCargo(0);
        assertNull(cargo.getCargoArray()[0], "First compartment should be empty");

        cargo.removeCargo(1);
        assertNull(cargo.getCargoArray()[1], "Second compartment should be empty");

    }

    //test to check if passed index is valid
    @Test
    void test_removeCargo_invalidIndex(){

        // tries to remove from a negative index
        assertThrows(IllegalArgumentException.class, () -> cargo.removeCargo(-1),
                "Should throw IllegalArgumentException for invalid index");

        // tries to remove from an index >= maxCompartments
        assertThrows(IllegalArgumentException.class, () -> cargo.removeCargo(2),
                "Should throw IllegalArgumentException for invalid index");

        // tries to remove from an already empty index
        assertThrows(IllegalStateException.class, () -> cargo.removeCargo(0),
                "Should throw IllegalStateException for empty compartment");


    }


    //test to make sure credits aren't given to an empty cargo
    @Test
    void test_computeCreditsEmpty() {

        // checks total credits is equal to zero
        assertEquals(0, cargo.computeCredits(), "Should return 0 for an empty CargoHold");
    }


    // test to check if right amount of credit is given
    @Test
    void test_computeCreditsGeneral() {

        cargo.addCargo(GoodsType.BLUE);
        cargo.addCargo(GoodsType.GREEN);

        assertEquals(3, cargo.computeCredits(), "Should return 3 for one blue and one green item");
    }

    // checking if credits are calculated correctly after removing (updating) items
    @Test
    void test_computeCreditsAfterRemoval() {

        cargo.addCargo(GoodsType.BLUE);
        cargo.addCargo(GoodsType.GREEN);

        // removes the blue item
        cargo.removeCargo(0);

        // checks if 2 credits are given (only green item remaining)
        assertEquals(2, cargo.computeCredits(), "Should return 2 for a green item");
    }





}
