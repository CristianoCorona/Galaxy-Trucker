package it.polimi.ingsw.app.client.LightModel.component;


public class LightBattery extends LightComponent{
    private int currentBatteries;

    public LightBattery (LightConnector north, LightConnector west, LightConnector south, LightConnector east, int maxCapacity){
        super(north, west, south, east);
        component_code = "BatteryComponent";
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
        return  component_code + '\'' +
                ", currentBatteries=" + currentBatteries;
    }
}
