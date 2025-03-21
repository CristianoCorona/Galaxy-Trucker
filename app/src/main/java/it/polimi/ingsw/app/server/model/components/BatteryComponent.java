package it.polimi.ingsw.app.server.model.components;

public class BatteryComponent extends Component {

    private int currentBatteries;

    // Constructor method
    public BatteryComponent(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code, int maxCapacity) {
        super(orientation, north, west, south, east);
        this.currentBatteries = maxCapacity;
    }

    @Override
    public void useBattery(){
        if(currentBatteries == 0){
            throw new IllegalStateException("Battery has been emptied");
        }
        currentBatteries--;
    }

    @Override
    public int getCurrentBatteries() {
        return currentBatteries;
    }

}
