package it.polimi.ingsw.app.client.LightModel.component;

public class LightEngine extends LightComponent{
    protected int strength;

    public LightEngine(LightConnector north, LightConnector west, LightConnector south, LightConnector east){
        super(north, west, south, east);
        component_code = "Engine";
        strength = 1;
    }

    public int getPrimaryInfo(){
        return strength;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                ", strength=" + strength;
    }
}
