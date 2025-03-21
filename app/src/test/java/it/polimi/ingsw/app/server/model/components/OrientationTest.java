package it.polimi.ingsw.app.server.model.components;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class OrientationTest{
    private Orientation orientation;

    @Test
    void northRotatedRightShoudBeEast(){
        orientation = Orientation.NORTH;
        Assertions.assertEquals(Orientation.EAST, orientation.rightRotate());
    }
    @Test
    void eastRotatedRightShoudBeSouth(){
        orientation = Orientation.EAST;
        Assertions.assertEquals(Orientation.SOUTH, orientation.rightRotate());
    }

    @Test
    void eastRotatedLeftShoudBeNorth(){
        orientation = Orientation.EAST;
        Assertions.assertEquals(Orientation.NORTH, orientation.leftRotate());
    }
    @Test
    void northRotatedLeftShoudBeWest(){
        orientation = Orientation.NORTH;
        Assertions.assertEquals(Orientation.WEST, orientation.leftRotate());
    }
}
