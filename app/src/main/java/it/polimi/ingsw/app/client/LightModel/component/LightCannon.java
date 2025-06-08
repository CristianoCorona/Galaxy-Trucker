package it.polimi.ingsw.app.client.LightModel.component;

import it.polimi.ingsw.app.server.model.components.Orientation;

public class LightCannon extends LightComponent{
    protected float strength;
    public LightCannon(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        super(north, west, south, east);
        component_code = "Cannon";
        strength = 1;
    }
    public void setPrimaryInfo(int info){ // To set strenght on rotation.
        strength = info;
    }

    public int getPrimaryInfo(){
        float aux = strength*10; // Do not remove aux!
        int out = (int) aux;
        return out;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                ", strength=" + strength;
    }

}
