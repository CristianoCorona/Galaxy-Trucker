package it.polimi.ingsw.app.server.model;
import it.polimi.ingsw.app.server.model.player.Ship;
import javafx.geometry.Orientation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ShipTest {

    private Ship ship;
    private final static boolean[][] constraints = {{false,false,false,true,false,false,false}, //First flight board
                                        {false,false,true,true,true,false,false},
                                        {false,true,true,true,true,true,false},
                                        {false,true,true,true,true,true,false},
                                        {false,true,true,false,true,true,false}};
    private final static int starting_row = 2;
    private final static int starting_col = 3;
    private final static Connector uni = new UniversalPipe();
    private final static Connector two = new TwoPipe();
    private final static Connector one = new OnePipe();
    private final static Connector smooth = new SmoothSide();

    private static Ship correct_ship1; //tests for (double)cannon and (double)engines condition
    private static Ship correct_ship2; //only structural: testing if two smooth sides are ok
    private static Ship wrong_ship1; //component in front of a cannon
    private static Ship wrong_ship2; //only structural: illegal connection one--two

    private static Ship disconnected_ship1; //far-away disconnected parts
    private static Ship disconnected_ship2; //disconnected because of smooth---smooth


    //empty ship, it just contains the starting cabin
    @BeforeEach
    public void setUp() {
        ship = new Ship(constraints, starting_row, starting_col);
    }

    @BeforeAll
    public static void setUpShips() {
        //correct n1
        Component c1 = new Cannon(smooth,one,two,one);
        Component c2 = new CargoHold(two,one,uni,smooth,4);
        Component c3 = new Engine (uni,two,smooth,one);
        Component c4 = new DoubleCannon(smooth,one,two,one);
        c4.leftRotate();
        Component c5 = new LifeSupportSystem(uni,two,one,one,"Orange");
        Component c6 = new ShieldGenerator(uni,one,two,one);
        Component c7 = new DoubleEngine(smooth,one,smooth,two);

        correct_ship1 = new Ship(constraints, starting_row, starting_col);

        correct_ship1.weldComponent(c1,starting_row,starting_col+1);
        correct_ship1.weldComponent(c2,starting_row,starting_col+2);
        correct_ship1.weldComponent(c3,starting_row+1,starting_col+1);
        correct_ship1.weldComponent(c4,starting_row+1,starting_col);
        correct_ship1.weldComponent(c5,starting_row,starting_col-1);
        correct_ship1.weldComponent(c6,starting_row-1,starting_col-1);
        correct_ship1.weldComponent(c7,starting_row,starting_col+2);

        //correct n2
        Component c8 = new StructuralComponent(smooth,two,smooth,two);
        Component c9 = new StructuralComponent(one,smooth,smooth,two);
        Component c10 = new StructuralComponent(smooth,two,two,smooth);

        correct_ship2 = new Ship(constraints, starting_row, starting_col);

        correct_ship2.weldComponent(c8,starting_row, starting_col+1);
        correct_ship2.weldComponent(c9,starting_row+1,starting_col);
        correct_ship2.weldComponent(c10,starting_row+1,starting_col+1);

        //wrong n1
        wrong_ship1 = new Ship(constraints, starting_row, starting_col);

        wrong_ship1.weldComponent(c4,starting_row-1,starting_col);
        wrong_ship1.weldComponent(c1,starting_row,starting_col+1);
        wrong_ship1.weldComponent(c8,starting_row+1,starting_col+2);


        //wrong n2
        wrong_ship2 = new Ship(constraints, starting_row, starting_col);

        wrong_ship2.weldComponent(c10,starting_row,starting_col+1);
        wrong_ship2.weldComponent(c9,starting_row+1,starting_col+1);
        wrong_ship2.weldComponent(c8,starting_row-1,starting_col+1);

        //disconnected ship1

        disconnected_ship1 = new Ship(constraints, starting_row, starting_col);

        disconnected_ship1.weldComponent(c9,disconnected_ship.getGridColLength(),1); //bottom left corner
        disconnected_ship1.weldComponent(c10,disconnected_ship.getGridColLength(),2);
        disconnected_ship1.weldComponent(c5,disconnected_ship.getGridColLength()-1,1);
        disconnected_ship1.weldComponent(c4,starting_row-1,starting_col);
        disconnected_ship1.weldComponent(c3,starting_row,starting_col+1);

        //disconnected_ship2

        disconnected_ship2 = new Ship(constraints, starting_row, starting_col);

        disconnected_ship2.weldComponent(c2,starting_row+1,starting_col);
        disconnected_ship2.weldComponent(c9,starting_row+1,starting_col+1);
        disconnected_ship2.weldComponent(c8,starting_row+1,starting_col+2);
    }



    @Test
    public void testConstructor() {
        Component starting_cabin=new Cabin(Orientation.NORTH,uni,uni,uni,uni);
        assertEquals(ship.getFromGrid(starting_row, starting_col).get(),starting_cabin);
        assert(ship.getGridRowLength()==constraints[0].length);
        assert(ship.getGridColLength()==constraints.length);
    }

    //Sideboard
    @Test
    public void testSideboardShouldNotExceedTwo() {
        Component test = new Cannon(uni,uni,uni,uni);
        ship.componentToSideboard(test);
        ship.componentToSideboard(test);
        assertThrows(FullSideboardExc.class,()->{ship.componentToSideboard(test);});
    }

    @Test
    public void testSideboardShouldNotAllowInconsistentAccess() {
        assertThrows(InvalidSpaceExc.class,()->ship.componentFromSideboard(-1));
        assertThrows(InvalidSpaceExc.class,()->ship.componentFromSideboard(2));
        assertThrows(EmptyExc.class,()->ship.componentFromSideboard(0));
    }

    @Test
    public void testSideboardShouldRemoveAndReturnComponent() {
        Component first = new Cannon(uni,uni,uni,uni);
        Component second = new Engine(uni,uni,uni,uni);
        ship.componentToSideboard(first);
        ship.componentToSideboard(second);
        assertEquals(ship.componentFromSideboard(0),first);
        assert(ship.getSideboard()[0]==null);
        assertEquals(ship.componentFromSideboard(1),second);
        assert(ship.getSideboard()[0]==null && ship.getSideboard()[0]==null);
    }

    //Welding and Deletion
    @Test
    public void testShipShouldAddToGridAndMap(){
        Component test = new Cannon(uni,uni,uni,uni);
        int row_test = starting_row+1;
        int col_test = starting_col+1;
        ship.weldComponent(test,row_test,col_test);
        assertEquals(ship.getFromGrid(row_test,col_test).get(),test);
        assert(ship.getComponents_map().containsKey(test.getCode()));
        assert(ship.getComponents_map().get(test.getCode()).contains(test));
    }

    @Test
    public void testShipShouldNotAddComponent(){
        Component test = new Cannon(uni,uni,uni,uni);
        int row_test_wrong = constraints.length+2;
        int col_test_wrong = constraints[0].length+1;
        assertThrows(InvalidSpaceExc.class,()->ship.weldComponent(test,row_test_wrong,col_test_wrong)); //completely out
        assertThrows(InvalidSpaceExc.class,()->ship.weldComponent(test,starting_row,starting_col)); //already occupied by starting cabin
        assertThrows(InvalidSpaceExc.class,()->ship.weldComponent(test,0,0));//false in the constraints
    }

    @Test
    public void testShipShouldDestroyComponent(){
        assert(ship.getComponents_map().containsKey("Cabin"));
        Component test = new Cabin(two,uni,smooth,uni);
        ship.weldComponent(test,starting_row,starting_col+1);
        assert(ship.getComponents_map().get("Cabin").contains(test));
        ship.destroyComponent(starting_row,starting_col);
        assert(ship.getFromGrid(starting_row,starting_col).isEmpty());
        ship.destroyComponent(starting_row,starting_col+1);
        assert(!ship.getComponents_map().containsKey("Cabin"));
    }

    @Test
    public void testShipShouldNotDestroyComponent(){
        assertThrows(EmptyExc.class,()->ship.destroyComponent(starting_row+1,starting_col));
        assertThrows(OutOfBoundsExc.class,()->ship.destroyComponent(-1,1));
    }

    //checkConnections()
    @Test
    public void testShouldApproveConnections(){
        assert(ship.checkConnections());
        assert(correct_ship1.checkConnections());
        assert(correct_ship2.checkConnections());
        assert(disconnected_ship1.checkConnections());
        assert(disconnected_ship2.checkConnections());
    }

    @Test
    public void testShouldNotApproveConnections(){
        assert(!wrong_ship1.checkConnections());
        assert(!wrong_ship2.checkConnections());
    }

    //checkIslands()
    @Test
    public void testShouldNotFindIslands(){
        assert(ship.checkIslands());
        assert(correct_ship1.checkIslands());
        assert(correct_ship2.checkIslands());
        assert(!disconnected_ship1.checkIslands());
        assert(!disconnected_ship2.checkIslands());
    }

}
