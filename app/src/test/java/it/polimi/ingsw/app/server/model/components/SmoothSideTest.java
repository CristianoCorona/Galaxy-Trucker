package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SmoothSideTest{
    private Connector smooth_side;
    private Connector aux_pipe; 

    @Test
    void smoothSideOnePipeShouldNotConnect(){
        smooth_side = new SmoothSide("SmoothSide");
        aux_pipe = new OnePipe("OnePipe"); 
        Assertions.assertEquals(false, smooth_side.checkConnector(aux_pipe));
    }
    @Test
    void smoothSideTwoPipeShouldNotConnect(){
        smooth_side = new SmoothSide("SmoothSide");
        aux_pipe = new TwoPipe("TwoPipe");
        Assertions.assertEquals(false, smooth_side.checkConnector(aux_pipe));
    }
    @Test
    void smoothSideUniversalPipeShouldNotConnect(){
        smooth_side = new SmoothSide("SmoothSide");
        aux_pipe = new UniversalPipe("UniversalPipe");
        Assertions.assertEquals(false, smooth_side.checkConnector(aux_pipe));
    }
    @Test
    void smoothSideSmoothSideShouldConnect(){
        smooth_side = new SmoothSide("SmoothSide");
        aux_pipe = new SmoothSide("SmoothSide");
        Assertions.assertEquals(true, smooth_side.checkConnector(aux_pipe));
    }
}
