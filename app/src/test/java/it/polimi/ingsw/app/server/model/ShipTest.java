package it.polimi.ingsw.app.server.model;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.Ship;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
        correct_ship1.weldComponent(c7,starting_row,starting_col-2);

        //correct n2
        Component c8 = new StructuralModule(smooth,two,smooth,two);
        Component c9 = new StructuralModule(one,smooth,smooth,two);
        Component c10 = new StructuralModule(smooth,two,two,smooth);

        correct_ship2 = new Ship(constraints, starting_row, starting_col);

        correct_ship2.weldComponent(c8,starting_row, starting_col+1);
        correct_ship2.weldComponent(c9,starting_row+1,starting_col);
        correct_ship2.weldComponent(c10,starting_row+1,starting_col+1);

        //wrong n1
        wrong_ship1 = new Ship(constraints, starting_row, starting_col);

        Component c4_0 = new DoubleCannon(smooth,one,two,one);
        Component c1_0 = new Cannon(smooth,one,two,one);
        Component c8_0 = new StructuralModule(smooth,two,smooth,two);



        wrong_ship1.weldComponent(c4_0,starting_row-1,starting_col);
        wrong_ship1.weldComponent(c1_0,starting_row,starting_col+1);
        wrong_ship1.weldComponent(c8_0,starting_row+1,starting_col+2);


        //wrong n2
        Component c10_1 = new StructuralModule(smooth,two,two,smooth);
        Component c9_1 = new StructuralModule(one,smooth,smooth,two);
        Component c8_1 = new StructuralModule(smooth,two,smooth,two);


        wrong_ship2 = new Ship(constraints, starting_row, starting_col);

        wrong_ship2.weldComponent(c10_1,starting_row,starting_col+1);
        wrong_ship2.weldComponent(c9_1,starting_row+1,starting_col+1);
        wrong_ship2.weldComponent(c8_1,starting_row-1,starting_col+1);

        //disconnected ship1

        Component c9_2 = new StructuralModule(one,smooth,smooth,two);
        Component c10_2 = new StructuralModule(smooth,two,two,smooth);
        Component c3_2 = new Engine (uni,two,smooth,one);
        Component c4_2 = new DoubleCannon(smooth,one,two,one);
        c4_2.leftRotate();
        Component c5_2 = new LifeSupportSystem(uni,two,one,one,"Orange");


        disconnected_ship1 = new Ship(constraints, starting_row, starting_col);

        disconnected_ship1.weldComponent(c9_2,disconnected_ship1.getGridColLength()-1,1); //bottom left corner
        disconnected_ship1.weldComponent(c10_2,disconnected_ship1.getGridColLength()-1,2);
        disconnected_ship1.weldComponent(c5_2,disconnected_ship1.getGridColLength()-2,1);
        disconnected_ship1.weldComponent(c4_2,starting_row-1,starting_col);
        disconnected_ship1.weldComponent(c3_2,starting_row,starting_col+1);

        //disconnected_ship2

        Component c2_3 = new CargoHold(two,one,uni,smooth,4);
        Component c8_3 = new StructuralModule(smooth,two,smooth,two);
        Component c9_3 = new StructuralModule(one,smooth,smooth,two);


        disconnected_ship2 = new Ship(constraints, starting_row, starting_col);

        disconnected_ship2.weldComponent(c2_3,starting_row+1,starting_col);
        disconnected_ship2.weldComponent(c9_3,starting_row+1,starting_col+1);
        disconnected_ship2.weldComponent(c8_3,starting_row+1,starting_col+2);
    }



    @Test
    public void testConstructor() throws OutOfBoundsExc{
        assertEquals(ship.getFromGrid(starting_row, starting_col).get().getComponentCode(),"Cabin");
        assert(ship.getGridRowLength()==constraints[0].length);
        assert(ship.getGridColLength()==constraints.length);
    }

    //Sideboard
    @Test
    public void testSideboardShouldNotExceedTwo() throws NoMoreSpaceExc{
        Component test = new Cannon(uni,uni,uni,uni);
        ship.componentToSideboard(test);
        ship.componentToSideboard(test);
        assertThrows(NoMoreSpaceExc.class,()->{ship.componentToSideboard(test);});
    }

    @Test
    public void testSideboardShouldNotAllowAccessToEmptySlot() {
        assertThrows(EmptyExc.class,()->ship.componentFromSideboard(0));
    }

    @Test
    public void testSideboardShouldRemoveAndReturnComponent() throws NoMoreSpaceExc{
        Component first = new Cannon(uni,uni,uni,uni);
        Component second = new Engine(uni,uni,uni,uni);
        ship.componentToSideboard(first);
        ship.componentToSideboard(second);
        assertEquals(ship.componentFromSideboard(0),first);
        assert(ship.getSideboard().getFirst().isEmpty());
        assertEquals(ship.componentFromSideboard(1),second);
        assert(ship.getSideboard().getFirst().isEmpty() && ship.getSideboard().get(1).isEmpty());
    }

    //Welding and Deletion
    @Test
    public void testShipShouldAddToGridAndMap() throws OutOfBoundsExc{
        Component test = new Cannon(uni,uni,uni,uni);
        int row_test = starting_row+1;
        int col_test = starting_col+1;
        ship.weldComponent(test,row_test,col_test);
        assertEquals(ship.getFromGrid(row_test,col_test).get(),test);
        assert(ship.getComponents_map().containsKey(test.getComponentCode()));
        assert(ship.getComponents_map().get(test.getComponentCode()).contains(test));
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
    public void testShipShouldDestroyComponent() throws EmptyExc,OutOfBoundsExc{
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
