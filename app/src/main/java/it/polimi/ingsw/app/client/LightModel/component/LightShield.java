package it.polimi.ingsw.app.client.LightModel.component;

public class LightShield extends LightComponent{
    public LightShield(LightConnector north, LightConnector west, LightConnector south, LightConnector east){
        super(north, west, south, east);
        component_code = "ShieldComponent";
    }
    @Override
    public String toString() {
        return component_code;  //todo: maybe also what side it's protected by this shield?
    }
}
