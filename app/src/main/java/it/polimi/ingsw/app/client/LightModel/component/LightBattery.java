package it.polimi.ingsw.app.client.LightModel.component;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.server.model.components.connectors.Connector;

public class LightBattery extends LightComponent{
    private int currentBatteries;

    @JsonCreator
    public LightBattery(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn,
            @JsonProperty("maxCapacity") int maxCapacity
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        this.component_code = "Batt";
        this.currentBatteries = maxCapacity;
    }

    public void removeUnit(int toRemove) {
        currentBatteries -= toRemove;
    }
    public int getPrimaryInfo() {
        return currentBatteries;
    }

    @Override
    public String toString() {
        return  component_code + '\n' +
                + currentBatteries;
    }
}
