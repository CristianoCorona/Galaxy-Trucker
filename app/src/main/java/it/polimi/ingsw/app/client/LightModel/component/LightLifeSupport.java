package it.polimi.ingsw.app.client.LightModel.component;

import it.polimi.ingsw.app.server.model.components.Type;

public class LightLifeSupport extends LightComponent {
    private final LightType type;

    public LightLifeSupport(LightConnector north, LightConnector west, LightConnector south, LightConnector east,String color) {
        super(north, west, south, east);
        component_code = "LifeSupportSystem";
        if (color.equals("Orange"))
            type  = LightType.ORANGE_ALIEN;
        else
            type = LightType.PURPLE_ALIEN;
    }


    public LightType getType(){
        return type;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                ", type=" + type;
    }
}
