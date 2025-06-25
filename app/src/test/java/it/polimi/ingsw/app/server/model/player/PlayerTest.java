
package it.polimi.ingsw.app.server.model.player;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.CriterionType;
import it.polimi.ingsw.app.server.model.components.*;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


class PlayerTest {

    private final static int starting_row = 2;
    private final static int starting_col = 3;
    private final static Connector uni = new UniversalPipe();
    private final static Connector two = new TwoPipe();
    private final static Connector one = new OnePipe();
    private final static Connector smooth = new SmoothSide();

    private static Player player;

    private final static boolean[][] constraints = {{false,false,false,true,false,false,false}, //First flight board
            {false,false,true,true,true,false,false},
            {false,true,true,true,true,true,false},
            {false,true,true,true,true,true,false},
            {false,true,true,false,true,true,false}};

    @BeforeEach
    public void setUp(){
        player = new Player(PlayerColor.BLUE, "Turing", constraints);

        Component LB_Cannon = new Cannon(smooth, smooth, one, smooth);
        Component LB_Cabin = new Cabin(smooth, smooth, one, one);
        Component doubleEngine = new DoubleEngine(one, smooth, smooth, two);
        Component LW_Cannon = new Cannon(smooth, smooth, one, smooth);
        Component TopLeftCabin = new Cabin(smooth, one, two, uni);
        Component purpleLSS = new LifeSupportSystem(two, one, two, uni, "Purple");
        Component leftEngine = new  Engine(two, two, smooth, smooth);
        Component frontCannon = new Cannon(smooth, one, two, smooth);
        Component middleEngine = new Engine(uni, uni, smooth, uni);
        Component specialCargo1 = new SpecialCargoHold(smooth, smooth, two, smooth, 1);
        Component battery = new BatteryComponent(two, one, two, uni, 3);
        Component orangeLSS = new LifeSupportSystem(two, uni, two, one, "Orange");
        Component rightEngine = new Engine(two, smooth, smooth, smooth);
        Component normalCargo3 = new CargoHold(smooth, one, uni, smooth, 3);
        Component RB_Cabin = new Cabin(uni, one, uni, smooth);
        Component doubleCannon = new DoubleCannon(smooth, uni, smooth, smooth);

        LB_Cannon.leftRotate();
        LW_Cannon.leftRotate();
        doubleCannon.rightRotate();

        player.setCurrentPick(LB_Cannon);
        player.weldComponent(2,1);

        player.setCurrentPick(LB_Cabin);
        player.weldComponent(3,1);

        player.setCurrentPick(doubleEngine);
        player.weldComponent(4,1);

        player.setCurrentPick(LW_Cannon);
        player.weldComponent(1,2);

        player.setCurrentPick(TopLeftCabin);
        player.weldComponent(2,2);

        player.setCurrentPick(purpleLSS);
        player.weldComponent(3,2);

        player.setCurrentPick(leftEngine);
        player.weldComponent(4,2);

        player.setCurrentPick(frontCannon);
        player.weldComponent(1,3);

        player.setCurrentPick(middleEngine);
        player.weldComponent(3,3);

        player.setCurrentPick(specialCargo1);
        player.weldComponent(1,4);

        player.setCurrentPick(battery);
        player.weldComponent(2,4);

        player.setCurrentPick(orangeLSS);
        player.weldComponent(3,4);

        player.setCurrentPick(rightEngine);
        player.weldComponent(4,4);

        player.setCurrentPick(normalCargo3);
        player.weldComponent(2,5);

        player.setCurrentPick(RB_Cabin);
        player.weldComponent(3,5);

        player.setCurrentPick(doubleCannon);
        player.weldComponent(4,5);

        if(player.getComponent(2,1).isPresent()){
            assertEquals(2,player.getComponent(2,1).get().getRow());
            assertEquals(1,player.getComponent(2,1).get().getCol());
        }


    }

    @Test
    void test_ShouldNotWeldComponent(){
    assertThrows(HandEmptyExc.class, ()-> player.weldComponent(0,3));
    player.setCurrentPick(null);
    assertThrows(WrongItemExc.class, ()-> player.weldComponent(0,3));
    }

    @Test
    void test_ShouldNotPutInSideBoard(){
        player.setCurrentPick(null);
        assertThrows(WrongItemExc.class, ()-> player.toSideBoard(new StructuralModule(smooth,smooth,smooth,smooth)));
    }


    @Test
    void test_ShouldHaveStartingCabin(){
        assertEquals("Cabin" ,player.getComponent(2,3).get().getComponentCode());
        assertEquals(PlayerColor.BLUE, player.getRocket().getColor());
    }

    @Test
    void test_ShouldAdd_GoodsToComponent(){
        player.addToComponent(3, 1, 4); //red to specialcargohold
        player.addToComponent(1, 2, 5); //green to cargohold
        player.addToComponent(1, 2, 5);
        player.addToComponent(1, 2, 5);

        assertEquals(6, player.getComponent(2,5).get().getPrimaryInfo());
        assertEquals(4, player.getComponent(1,4).get().getPrimaryInfo());
    }

    @Test
    void test_ShouldNot_AddGoodsToComponent() {
        player.addToComponent(3, 1, 4);
        player.addToComponent(1, 2, 5);
        player.addToComponent(1, 2, 5);

        assertThrows(InvalidComponentExc.class,()->player.addToComponent(3, 2, 5)); //normal cargo can't hold red goods
        assertThrows(InvalidComponentExc.class, () -> player.addToComponent(1, 2, 4));  //exception thrown if you try to add to an invalid component (i.e. battery)
        assertThrows(EmptyExc.class, () -> player.addToComponent(1, 0, 3)); //exception thrown if you try to add to an empty space
        assertThrows(OutOfBoundsExc.class, () -> player.addToComponent(1, 5, 7)); //outofbounds
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> player.addToComponent(4, 2, 5)); //non-existent type of goods
        assertThrows(NoMoreSpaceExc.class, ()-> player.addToComponent(1,1,4)); //special cargo already full


        player.addToComponent(1, 2, 5);
        assertThrows(NoMoreSpaceExc.class, ()-> player.addToComponent(1,2,5 )); //cargo already full

    }


    @Test
    void test_shouldAddCrewmates(){
        player.addCrewmate(3,1,0); //2 humans to LB_cabin
        player.addCrewmate(2,2,1); //1 purple alien to TopLeft_Cabin
        player.addCrewmate(2,3,0); //2 humans to starting cabin
        player.addCrewmate(3,5,2); //1 orange alien to RB_Cabin

        player.computeCriterion(CriterionType.CREW_NUMBER);
        assertEquals(6, player.getCrewmatesNumber());
    }

    @Test
    void test_ShouldNot_AddCrewmates(){
        assertThrows(InvalidComponentExc.class, ()->player.addCrewmate(2, 3, 2)); //can't add aliens to starting cabin
        assertThrows(NoSupportSystemExc.class, ()->player.addCrewmate(2, 2, 2)); //can't add different color alien next to support system
        assertThrows(InvalidComponentExc.class, ()->player.addCrewmate(4, 2, 1)); //can't add aliens to engine

        player.addCrewmate(2, 2, 1);
        assertEquals(Type.PURPLE_ALIEN, player.getComponent(2,2).get().getType()); //checks if correct type is added
        assertThrows(NoMoreSpaceExc.class, ()-> player.addCrewmate(2, 2, 1)); //cabin is already full, can't add more
        assertThrows(AlienLimitReachedExc.class, ()-> player.addCrewmate(3, 1, 1)); //trying to add purple alien to another cabin while the ship already contains 1 purple alien
        player.addCrewmate(2,3,0);
        player.addCrewmate(3,1,0);
        player.addCrewmate(3,5,0);
        assertThrows(AlreadyFinishedExc.class, ()-> player.addCrewmate(2, 2, 1));
        assertThrows(IllegalArgumentException.class, ()-> player.addCrewmate(2,2,3));

    }

    @Test
    void test_shouldRemoveFromComponent() throws NoMoreToRemoveExc {
        player.addCrewmate(3,1,0); //humans to LB_cabin
        player.addCrewmate(2,2,1); //purple alien to TopLeft_Cabin
        player.addCrewmate(2,3,0); //humans to starting cabin
        player.addCrewmate(3,5,2); //orange alien to RB_Cabin

        player.computeCriterion(CriterionType.CREW_NUMBER);
        assertEquals(6, player.getCrewmatesNumber());

        //removeFromComponent for Cabins
        player.removeFromComponent(2,3,1); //removing 1 human from starting cabin
        assertEquals(5, player.getCrewmatesNumber());

        //removeFromComponent for BatteryComponent
        player.removeFromComponent(2,4,1); //removing 1 battery from BatteryComponent
        assertEquals(2, player.getComponent(2,4).get().getPrimaryInfo());
        player.removeFromComponent(2,4,1);
        assertEquals(1, player.getComponent(2,4).get().getPrimaryInfo());

        //removeFromComponent for CargoHold
        ArrayList<Optional<GoodsType>> cargoArray = player.getComponent(2,5).get().getCargoArray();

        player.addToComponent(2,2,5); //adding a yellow
        player.addToComponent(0,2,5); //adding a blue
        player.addToComponent(1,2,5); //adding a green

        player.removeFromComponent(2,5,1); //removes blue at position 1

        assertEquals(Optional.of(GoodsType.YELLOW), cargoArray.get(0));
        assertEquals(Optional.empty(), cargoArray.get(1));
        assertEquals(Optional.of(GoodsType.GREEN), cargoArray.get(2));
    }

    @Test
    void test_isShipEquipped(){
        assertFalse(player.isShipEquipped()); //all cabins start empty, so ship isnt ready

        player.addCrewmate(3,1,0); //2 humans to LB_cabin
        player.addCrewmate(2,2,1); //purple alien to TopLeft_Cabin
        player.addCrewmate(2,3,0); //2 humans to starting cabin

        assertFalse(player.isShipEquipped()); //still, not all the cabins are full

        player.addCrewmate(3,5,2); //orange alien to RB_Cabin
        assertTrue(player.isShipEquipped()); //now all cabins are full so  ship is ready

    }

    @Test
    void test_computeCriterion(){
        assertEquals(0, player.computeCriterion(CriterionType.CREW_NUMBER));
        player.addCrewmate(3,1,0); //2 humans to LB_Cabin
        player.addCrewmate(2,2,1); //1 purple alien to TopLeft_Cabin
        player.addCrewmate(2,3, 0); //2 humans to starting cabin
        player.addCrewmate(3,5,2); //1 orange alien to RB_Cabin

        assertEquals(6, player.computeCriterion(CriterionType.CREW_NUMBER));

        assertEquals(5, player.computeCriterion(CriterionType.ENGINE_POWER));
        assertEquals(40, player.computeCriterion(CriterionType.CANNON_POWER));

        assertEquals(40, player.getCannonPower());
        assertEquals(5, player.getEnginePower());


    }


    @Test
    void test_DestroyComponent(){
        assertEquals(0, player.getDestroyedComponents());

        player.destroyComponent(1,3); //destroying front cannon

        assertEquals(1,player.getDestroyedComponents());
        assertEquals(Optional.empty(), player.getComponent(1,3));

        player.destroyComponent(1,2);
        player.destroyComponent(1,4);
        player.destroyComponent(3,2);

        assertEquals(4, player.getDestroyedComponents());
        assertEquals(Optional.empty(), player.getComponent(1,2));
        assertEquals(Optional.empty(), player.getComponent(1,4));
        assertEquals(Optional.empty(), player.getComponent(3,2));

    }

    @Test
    void test_improveCriterion() throws NoMoreToRemoveExc {
        player.addCrewmate(3,5,2);
        player.addCrewmate(2,2,1);

        player.computeCriterion(CriterionType.CANNON_POWER);
        player.computeCriterion(CriterionType.ENGINE_POWER);
        assertEquals(5, player.getEnginePower());
        assertEquals(40, player.getCannonPower());

        assertThrows(EmptyExc.class, ()-> player.improveCriterion(CriterionType.ENGINE_POWER,1,1,2,4));
        assertThrows(EmptyExc.class, ()-> player.improveCriterion(CriterionType.ENGINE_POWER,0,3,2,4));
        assertThrows(EmptyExc.class, ()-> player.improveCriterion(CriterionType.ENGINE_POWER,4,1,0,3));
        assertThrows(InvalidComponentExc.class, ()-> player.improveCriterion(CriterionType.ENGINE_POWER,4,1,2,5));

        player.setChoiceNeeded(true);  //metto manualmente la choiceNeeded a true per poter controllare che mi venga messo a falso da improveCriterion se li ho già usati
        assertTrue(player.getUsedForImprovement().isEmpty());

        player.improveCriterion(CriterionType.CANNON_POWER,4,5,2,4); //improving rotated double cannon on bottom right
        player.improveCriterion(CriterionType.ENGINE_POWER,4,1,2,4); //improving double engine bottom left
        assertThrows(InvalidComponentExc.class, ()-> player.improveCriterion(CriterionType.ENGINE_POWER,4,1,2,4)); //already used this double engine
        assertThrows(InvalidComponentExc.class, ()-> player.improveCriterion(CriterionType.CANNON_POWER,4,5,2,4)); //already used this double cannon
        assertThrows(InvalidComponentExc.class, ()-> player.improveCriterion(CriterionType.CANNON_POWER,2,1,2,4)); //single cannon
        assertThrows(InvalidComponentExc.class, ()->player.improveCriterion(CriterionType.ENGINE_POWER,4,2,2,4)); //single engine
        assertEquals(7, player.getEnginePower());
        assertEquals(50, player.getCannonPower());

        Component doubleEngine = player.getComponent(4,1).get();
        Component doubleCannon = player.getComponent(4,5).get();
        assertTrue(player.getUsedForImprovement().contains(doubleEngine));
        assertTrue(player.getUsedForImprovement().contains(doubleCannon));

        player.resetUsedForImprovement();
        assertTrue(player.getUsedForImprovement().isEmpty());


        assertEquals(1, player.getComponent(2,4).get().getPrimaryInfo()); //assicurati che le batterie siano correttamente rimosse
        player.getComponent(2,4).get().removeUnit(1);
        assertThrows(InvalidComponentExc.class, ()->player.improveCriterion(CriterionType.ENGINE_POWER,4,1,2,4));
        assertFalse(player.getChoiceNeeded());
        player.setShipSafe(true);
        assertTrue(player.getShipSafe());

    }

    @Test
    void test_checkShip(){
        player.addCrewmate(3,1,0);
        player.addCrewmate(2,2,1);
        player.addCrewmate(2,3,0);
        player.addCrewmate(3,5,2);

        assertTrue(player.isShipEquipped());
        assertTrue(player.isValidShip());
    }


    @Test
    void test_SellGoods() throws NoMoreSpaceExc {
        assertEquals(0, player.sellGoods());

        player.addToComponent(2, 2, 5); // Yellow (3) in CargoHold
        player.addToComponent(2, 2, 5); // Yellow (3) in CargoHold
        player.addToComponent(0, 2, 5); // Blue (1) in CargoHold
        player.addToComponent(3, 1, 4); // Red (4) in SpecialCargoHold

        assertEquals(11, player.sellGoods());

        // Now checking if CargoHolds/SpecialCargoHolds have been succesfully emptied
        HashMap<String, ArrayList<Component>> componentsMap = player.getShip().getComponents_map();

        // checks CargoHolds
        ArrayList<Component> cargoHolds = componentsMap.get("CargoHold");
        for (Component c : cargoHolds) {
            ArrayList<Optional<GoodsType>> cargoArray = c.getCargoArray();
            for (Optional<GoodsType> slot : cargoArray) {
                assertTrue(slot.isEmpty(), "CargoHold hasn't been emptied succesfully");
            }
        }

        // Checks SpecialCargoHolds
        ArrayList<Component> specialCargoHolds = componentsMap.get("SpecialCargoHold");
        for (Component c : specialCargoHolds) {
            ArrayList<Optional<GoodsType>> cargoArray = c.getCargoArray();
            for (Optional<GoodsType> slot : cargoArray) {
                assertTrue(slot.isEmpty(), "SpecialCargoHold hasn't been emptied succesfully");
            }
        }
        player.removeCredits(3);
    }

    @Test
    void test_hasBatteries(){
        assertTrue(player.hasBatteries());
        player.removeFromComponent(2,4,3);
        assertFalse(player.hasBatteries());
        assertThrows(NoMoreToRemoveExc.class,()-> player.removeFromComponent(2,4,3));
        assertThrows(EmptyExc.class, ()-> player.removeFromComponent(0,3,3));

        player.destroyComponent(2,4); //distruggo l'unico vano batterie
        assertFalse(player.hasBatteries());
    }

    @RepeatedTest(20)
    void rollDice(){
        int result = player.rollDices();
        assertTrue(result >= 2 && result <= 12);
    }

}
