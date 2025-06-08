package it.polimi.ingsw.app.client.LightModel.component;

public class LightDoubleEngine extends LightEngine{
    public LightDoubleEngine(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        super(north, west, south, east);
        component_code = "DoubleEngine";
        strength = 2;
    }

}
