package it.polimi.ingsw.app.client.LightModel.component;

public class LightStructuralModule extends LightComponent{
    public LightStructuralModule(LightConnector north, LightConnector west, LightConnector south, LightConnector east){
        super(north, west, south, east);
        component_code = "Stru";
    }
    @Override
    public String toString() {
        return component_code;
    }
}
