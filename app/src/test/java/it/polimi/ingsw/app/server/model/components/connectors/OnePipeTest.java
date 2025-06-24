package it.polimi.ingsw.app.server.model.components.connectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class OnePipeTest{
    private Connector one_pipe;
    private Connector aux_pipe; 

    @Test
    void onePipeOnePipeShouldConnect(){
        one_pipe = new OnePipe();
        aux_pipe = new OnePipe();
        Assertions.assertEquals(true, one_pipe.checkConnector(aux_pipe));
        Assertions.assertTrue(one_pipe.equals(aux_pipe));
    }
    @Test
    void onePipeUniversalPipeShouldConnect(){
        one_pipe = new OnePipe();
        aux_pipe = new UniversalPipe();
        Assertions.assertEquals(true, one_pipe.checkConnector(aux_pipe));
    }
    @Test
    void onePipeTwoPipeShouldNotConnect(){
        one_pipe = new OnePipe();
        aux_pipe = new TwoPipe(); 
        Assertions.assertEquals(false, one_pipe.checkConnector(aux_pipe));
    }
    @Test
    void onePipeSmoothSideShouldNotConnect(){
        one_pipe = new OnePipe();
        aux_pipe = new SmoothSide();
        Assertions.assertEquals(false, one_pipe.checkConnector(aux_pipe));
    }
}
