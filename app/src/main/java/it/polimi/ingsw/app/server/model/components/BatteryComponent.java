package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;

public class BatteryComponent extends Component {
    private int currentBatteries;

    // Constructor method
    public BatteryComponent(Connector north, Connector west, Connector south, Connector east, int maxCapacity) {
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
