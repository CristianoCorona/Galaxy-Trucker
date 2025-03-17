package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UniversalPipeTest{
    private Connector universal_pipe;
    private Connector aux_pipe; 

    @Test
    void universalPipeOnePipeShouldConnect(){
        universal_pipe = new UniversalPipe("UniversalPipe");
        aux_pipe = new OnePipe("OnePipe"); 
        Assertions.assertDoesNotThrow(() -> universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeTwoPipeShouldConnect(){
        universal_pipe = new UniversalPipe("UniversalPipe");
        aux_pipe = new TwoPipe("TwoPipe");
        Assertions.assertDoesNotThrow(() -> universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeUniversalPipeShouldConnect(){
        universal_pipe = new UniversalPipe("UniversalPipe");
        aux_pipe = new UniversalPipe("UniversalPipe");
        Assertions.assertDoesNotThrow(() -> universal_pipe.checkConnector(aux_pipe));
    }
    @Test
    void universalPipeSmoothSideShouldNotConnect(){
        universal_pipe = new UniversalPipe("UniversalPipe");
        aux_pipe = new SmoothSide("SmoothSide");
        Assertions.assertThrows(IllegalConnectionExc.class, () -> universal_pipe.checkConnector(aux_pipe));
    }
}
