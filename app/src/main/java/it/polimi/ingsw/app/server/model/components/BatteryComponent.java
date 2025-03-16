package it.polimi.ingsw.app.server.model.components;

public class BatteryComponent extends Component {

    private final int maxCapacity;
    protected int currentBatteries;
    protected final String component_code = "BatteryComponent";
    private Ship targetShip;

    public BatteryComponent(Orientation orientation, Connector north, Connector west, Connector south, Connector east, int maxCapacity) {
        super(orientation, north, west, south, east);
        this.maxCapacity = maxCapacity;
        this.currentBatteries = maxCapacity;
    }

    public void useBattery(){
        if(currentBatteries == 0){
            throw new IllegalStateException("Battery has been emptied");
        }
        currentBatteries--;
    }

    public int getCurrentBatteries() {
        return currentBatteries;
    }

    @Override
    public void insertCorrectShipHandler(Ship target_ship, Component target_component) {
    }

    @Override
    public void removeCorrectShipHandler(Ship target_ship, Component target_component) {

    }
}
