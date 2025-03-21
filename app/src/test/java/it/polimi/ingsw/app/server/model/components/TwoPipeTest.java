package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TwoPipeTest{
    private Connector two_pipe;
    private Connector aux_pipe; 

    @Test
    void twoPipeOnePipeShouldNotConnect(){
        two_pipe = new TwoPipe("TwoPipe");
        aux_pipe = new OnePipe("OnePipe"); 
        Assertions.assertEquals(false, two_pipe.checkConnector(aux_pipe));
    }
    @Test
    void twoPipeTwoPipeShouldConnect(){
        two_pipe = new TwoPipe("TwoPipe");
        aux_pipe = new TwoPipe("TwoPipe");
        Assertions.assertEquals(true, two_pipe.checkConnector(aux_pipe));
    }
    @Test
    void twoPipeUniversalPipeShouldConnect(){
        two_pipe = new TwoPipe("TwoPipe");
        aux_pipe = new UniversalPipe("UniversalPipe");
        Assertions.assertEquals(true, two_pipe.checkConnector(aux_pipe));
    }
    @Test
    void twoPipeSmoothSideShouldNotConnect(){
        two_pipe = new TwoPipe("TwoPipe");
        aux_pipe = new SmoothSide("SmoothSide");
        Assertions.assertEquals(false, two_pipe.checkConnector(aux_pipe));
    }
}
