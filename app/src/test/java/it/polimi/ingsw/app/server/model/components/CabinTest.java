package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CabinTest{
    private Cabin cabin;
    private Connector connector;

    @BeforeEach
    void setup(){
        connector = new SmoothSide("SmoothSide");
        cabin = new Cabin(Orientation.NORTH,connector ,connector ,connector ,connector ,"Cabin");// add orientation + connectors
    }

    @Test
    void threeOrMoreHumansShouldThrowExc(){
        Assertions.assertThrows(NoMoreSpaceExc.class, 
                () -> cabin.setCrewmates(Type.HUMAN, 3));
    }
    @Test
    void twoOrLessHumansShouldNotThrowExc(){
        Assertions.assertDoesNotThrow(() -> cabin.setCrewmates(Type.HUMAN, 2));
    }
    @Test
    void twoOrMoreAliensShoudThrowExc(){
        Assertions.assertThrows(NoMoreSpaceExc.class,
                () -> cabin.setCrewmates(Type.ORANGE_ALIEN, 2));
    }
    @Test
    void oneAlienShouldNotThrowExc(){
        Assertions.assertDoesNotThrow(() -> cabin.setCrewmates(Type.PURPLE_ALIEN, 1));
    }

    @Test
    void killingMoreThanCrewMembersTotalShouldThrowExc(){
        Assertions.assertThrows(NoMoreToKillExc.class,
                () -> cabin.killCrewmates(3));
    }
    @Test
    void killingLessOrEqualToTheCrewMembersTotalShouldNotThrowExc(){
        Assertions.assertDoesNotThrow(() -> cabin.killCrewmates(0));
    }
} 
