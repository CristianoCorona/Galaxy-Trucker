package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;

public class BatteryComponent extends Component {
    private int currentBatteries;

    @JsonCreator
    public BatteryComponent(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east, 
            @JsonProperty("maxCapacity") int maxCapacity
            ){
        super(north, west, south, east);
        this.component_code = "BatteryComponent";
        this.currentBatteries = maxCapacity;
    }

    @Override
    public void removeUnit(int toremove) throws NoMoreToRemoveExc{
        if(currentBatteries == 0 || toremove > currentBatteries){
            throw new NoMoreToRemoveExc();
        }
        currentBatteries -= toremove;
    }

    @Override
    public int getPrimaryInfo() {
        return currentBatteries;
    }

}
