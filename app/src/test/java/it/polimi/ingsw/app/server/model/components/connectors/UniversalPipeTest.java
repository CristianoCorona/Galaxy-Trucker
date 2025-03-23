package it.polimi.ingsw.app.server.model.components.connectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UniversalPipeTest{
    private Connector universal_pipe;
    private Connector aux_pipe; 

    @Test
    void universalPipeOnePipeShouldConnect(){
        universal_pipe = new UniversalPipe();
        aux_pipe = new OnePipe(); 
        Assertions.assertEquals(true, universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeTwoPipeShouldConnect(){
        universal_pipe = new UniversalPipe();
        aux_pipe = new TwoPipe();
        Assertions.assertEquals(true, universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeUniversalPipeShouldConnect(){
        universal_pipe = new UniversalPipe();
        aux_pipe = new UniversalPipe();
        Assertions.assertEquals(true, universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeSmoothSideShouldNotConnect(){
        universal_pipe = new UniversalPipe();
        aux_pipe = new SmoothSide();
        Assertions.assertEquals(false, universal_pipe.checkConnector(aux_pipe));
    }
}
