package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class OnePipeTest{
    private Connector one_pipe;
    private Connector aux_pipe; 

    @Test
    void onePipeOnePipeShouldConnect(){
        one_pipe = new OnePipe("OnePipe");
        aux_pipe = new OnePipe("OnePipe");
        Assertions.assertDoesNotThrow(() -> one_pipe.checkConnector(aux_pipe));
    }
    @Test
    void onePipeUniversalPipeShouldConnect(){
        one_pipe = new OnePipe("OnePipe");
        aux_pipe = new UniversalPipe("UniversalPipe");
        Assertions.assertDoesNotThrow(() -> one_pipe.checkConnector(aux_pipe));
    }
    @Test
    void onePipeTwoPipeShouldNotConnect(){
        one_pipe = new OnePipe("OnePipe");
        aux_pipe = new TwoPipe("TwoPipe"); 
        Assertions.assertThrows(IllegalConnectionExc.class, () -> one_pipe.checkConnector(aux_pipe));
    }
    @Test
    void onePipeSmoothSideShouldNotConnect(){
        one_pipe = new OnePipe("OnePipe");
        aux_pipe = new SmoothSide("SmoothSide");
        Assertions.assertThrows(IllegalConnectionExc.class, () -> one_pipe.checkConnector(aux_pipe));
    }
}
