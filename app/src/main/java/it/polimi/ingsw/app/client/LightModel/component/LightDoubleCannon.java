package it.polimi.ingsw.app.client.LightModel.component;


public class LightDoubleCannon extends LightCannon{
    public LightDoubleCannon(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        super(north, west, south, east);
        this.component_code = "DoubleCannon";
        strength = 2;
    }

    public void setPrimaryInfo(int info) {
        // Assuming orientation aligned with direction of the cannon.
        if (LightOrientation.values()[info] == LightOrientation.NORTH)
            strength = 2;
        else
            strength = 1;
    }

}
