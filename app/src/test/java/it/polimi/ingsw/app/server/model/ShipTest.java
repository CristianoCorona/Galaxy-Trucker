package it.polimi.ingsw.app.server.model;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.Ship;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;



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
        ship = new Ship(constraints);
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

        correct_ship1 = new Ship(constraints);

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

        correct_ship2 = new Ship(constraints);

        correct_ship2.weldComponent(c8,starting_row, starting_col+1);
        correct_ship2.weldComponent(c9,starting_row+1,starting_col);
        correct_ship2.weldComponent(c10,starting_row+1,starting_col+1);

        //wrong n1
        wrong_ship1 = new Ship(constraints);

        Component c4_0 = new DoubleCannon(smooth,one,two,two  );
        Component c1_0 = new Cannon(smooth,one,two,one);
        Component c8_0 = new StructuralModule(smooth,two,smooth,two);



        wrong_ship1.weldComponent(c4_0,starting_row-1,starting_col);
        wrong_ship1.weldComponent(c1_0,starting_row,starting_col+1);
        wrong_ship1.weldComponent(c8_0,starting_row+1,starting_col+1);


        //wrong n2
        Component c10_1 = new StructuralModule(smooth,two,two,smooth);
        Component c9_1 = new StructuralModule(one,smooth,smooth,two);
        Component c8_1 = new StructuralModule(smooth,two,smooth,two);


        wrong_ship2 = new Ship(constraints);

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


        disconnected_ship1 = new Ship(constraints);

        disconnected_ship1.weldComponent(c9_2,disconnected_ship1.getGridColLength()-1,1); //bottom left corner
        disconnected_ship1.weldComponent(c10_2,disconnected_ship1.getGridColLength()-1,2);
        disconnected_ship1.weldComponent(c5_2,disconnected_ship1.getGridColLength()-2,1);
        disconnected_ship1.weldComponent(c4_2,starting_row-1,starting_col);
        disconnected_ship1.weldComponent(c3_2,starting_row,starting_col+1);

        //disconnected_ship2

        Component c2_3 = new CargoHold(two,one,uni,smooth,4);
        Component c8_3 = new StructuralModule(smooth,two,smooth,two);
        Component c9_3 = new StructuralModule(one,smooth,smooth,two);


        disconnected_ship2 = new Ship(constraints);

        disconnected_ship2.weldComponent(c2_3,starting_row+1,starting_col);
        disconnected_ship2.weldComponent(c9_3,starting_row+1,starting_col+1);
        disconnected_ship2.weldComponent(c8_3,starting_row+1,starting_col+2);

        int firstRowIndex = correct_ship1.getFirstRowIndex();
        int firstColIndex = correct_ship1.getFirstColIndex();
    }



    @Test
    public void testConstructor() throws OutOfBoundsExc{
        assertEquals("Cabin", ship.getFromGrid(starting_row, starting_col).get().getComponentCode());
        assertEquals(ship.getGridRowLength(), constraints[0].length);
        assertEquals(ship.getGridColLength(), constraints.length);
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
        assertTrue(ship.getSideboard().getFirst().isEmpty());
        assertEquals(ship.componentFromSideboard(1),second);
        assertTrue(ship.getSideboard().getFirst().isEmpty() && ship.getSideboard().get(1).isEmpty());
    }

    //Welding and Deletion
    @Test
    public void testShipShouldAddToGridAndMap() throws OutOfBoundsExc{
        Component test = new Cannon(uni,uni,uni,uni);
        int row_test = starting_row+1;
        int col_test = starting_col+1;
        ship.weldComponent(test,row_test,col_test);
        assertEquals(ship.getFromGrid(row_test,col_test).get(),test);
        assertTrue(ship.getComponents_map().containsKey(test.getComponentCode()));
        assertTrue(ship.getComponents_map().get(test.getComponentCode()).contains(test));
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
        assertTrue(ship.getComponents_map().containsKey("Cabin"));
        Component test = new Cabin(two,uni,smooth,uni);
        ship.weldComponent(test,starting_row,starting_col+1);
        assertTrue(ship.getComponents_map().get("Cabin").contains(test));
        ship.destroyComponent(starting_row,starting_col);
        assertTrue(ship.getFromGrid(starting_row,starting_col).isEmpty());
        ship.destroyComponent(starting_row,starting_col+1);
        assertFalse(ship.getComponents_map().containsKey("Cabin"));
    }

    @Test
    public void testShipShouldNotDestroyComponent(){
        assertThrows(InvalidSpaceExc.class,()->ship.destroyComponent(starting_row+1,starting_col));
        assertThrows(InvalidSpaceExc.class,()->ship.destroyComponent(-1,1));
    }

    //checkConnections()
    @Test
    public void testShouldApproveConnections(){
        assertTrue(ship.checkConnections());
        assertTrue(correct_ship1.checkConnections());
        assertTrue(correct_ship2.checkConnections());
        assertTrue(disconnected_ship1.checkConnections());
        assertTrue(disconnected_ship2.checkConnections());
    }

    @Test
    public void testShouldNotApproveConnections(){
        assertFalse(wrong_ship1.checkConnections());
        assertFalse(wrong_ship2.checkConnections());
    }

    //checkIslands()
    @Test
    public void testShouldCheckIfConnected(){
        assertTrue(ship.checkIslands());
        assertTrue(correct_ship1.checkIslands());
        assertTrue(correct_ship2.checkIslands());
        assertFalse(disconnected_ship1.checkIslands());
        assertFalse(disconnected_ship2.checkIslands());
    }

    @Test
    public void testShouldHandleLifeSupportDestruction() {                //  |  cab    || life |
        //When we destroy a LifeSupportSystem, an alien supported might die          //  |start_cab|
        //Ship build
        assertTrue(ship.getFromGrid(starting_row, starting_col).isPresent());
        ship.getFromGrid(starting_row, starting_col).get().setPrimaryInfo(Type.HUMAN.ordinal());
        Connector[] connectors = {uni, uni, uni, uni};
        Component life = new LifeSupportSystem(1, connectors, "Orange");
        Component cabin = new Cabin(2, connectors);
        ship.weldComponent(cabin, starting_row - 1, starting_col);
        int life_row = starting_row - 1;
        int life_col = starting_col + 1;
        ship.weldComponent(life, life_row, life_col);
        //Legality
        cabin.setPrimaryInfo(Type.ORANGE_ALIEN.ordinal());
        assertTrue(ship.checkIslands());
        assertTrue(ship.checkConnections());
        //Destruction
        ship.destroyComponent(life_row, life_col);
        //Assertions
        assertTrue(ship.getFromGrid(life_row, life_col).isEmpty()); //LifeSupport destroyed
        assertTrue(ship.getFromGrid(life_row, life_col - 1).isPresent()); //cabin still there
        assertEquals(0, cabin.getPrimaryInfo());
        // |  life2 ||  cab    || life |
        //           |start_cab|
        ship.weldComponent(life,life_row,life_col);
        Component life2 = new LifeSupportSystem(2, connectors, "Orange");
        int life2_row = starting_row - 1;
        int life2_col = starting_col - 1;
        ship.weldComponent(life2,life2_row, life2_col);
        cabin.setPrimaryInfo(Type.ORANGE_ALIEN.ordinal());
        //Destruction
        ship.destroyComponent(life_row, life_col);
        //Assertions
        assertTrue(ship.getFromGrid(life_row, life_col).isEmpty()); //LifeSupport destroyed
        assertTrue(ship.getFromGrid(life_row, life_col - 1).isPresent()); //cabin still there
        assertEquals(1, cabin.getPrimaryInfo()); //cabin still full
        assertEquals(Type.ORANGE_ALIEN, cabin.getType()); //with the orange alien alive
        //now same structure, but life2 is Purple and alien dies
        ship.destroyComponent(life2_row, life2_col);
        assertEquals(0,cabin.getPrimaryInfo()); //now the alien dies
        ship.weldComponent(life,life_row,life_col);
        life2 = new LifeSupportSystem(1, connectors, "Purple");
        ship.weldComponent(life2,life_row,life2_col);
        cabin.setPrimaryInfo(Type.ORANGE_ALIEN.ordinal());
        ship.destroyComponent(life_row, life_col);
        //Assertions
        assertTrue(ship.getFromGrid(life_row, life_col).isEmpty()); //LifeSupport destroyed
        assertTrue(ship.getFromGrid(life_row, life_col - 1).isPresent()); //cabin still there
        assertEquals(0, cabin.getPrimaryInfo());
    }
}
