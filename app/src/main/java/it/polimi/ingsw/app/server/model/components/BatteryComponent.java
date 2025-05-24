package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;

public class BatteryComponent extends Component {
    private int currentBatteries;

    public BatteryComponent (Connector north, Connector west, Connector south,Connector east,int maxCapacity){
        super(north, west, south, east);
        component_code = "BatteryComponent";
        this.currentBatteries = maxCapacity;
    }

    @JsonCreator
    public BatteryComponent(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn,
            @JsonProperty("maxCapacity") int maxCapacity
            ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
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
