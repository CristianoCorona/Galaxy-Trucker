package it.polimi.ingsw.app.client.LightModel.component;



import java.util.Optional;

public class LightSpecialCargo extends LightCargoHold{
    public LightSpecialCargo(LightConnector north, LightConnector west, LightConnector south, LightConnector east, int maxCompartments) {
        super(north, west, south, east, maxCompartments);
        component_code = "SpecialCargoHold";
    }
}
