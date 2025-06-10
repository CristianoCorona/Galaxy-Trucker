package it.polimi.ingsw.app.client.LightModel.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LightCargoHold extends LightComponent{
    private final int maxCompartments; // 2 or 3 compartments
    protected ArrayList<Optional<LightGoodsType>> cargoArray;

    public LightCargoHold (LightConnector north, LightConnector west, LightConnector south, LightConnector east, int maxCompartments){
        super(north, west, south, east);
        component_code = "CargoHold";
        this.maxCompartments = maxCompartments;
        this.cargoArray = new ArrayList<>(maxCompartments);
        for(int i = 0; i < maxCompartments; i++)
            cargoArray.add(Optional.empty());
    }

    public void setPrimaryInfo(int cargotype)  {

        for (int i = 0; i < cargoArray.size(); i++) {
            if (cargoArray.get(i).isEmpty()) { // Finds first empty compartment
                cargoArray.set(i, Optional.of(LightGoodsType.values()[cargotype]));
                return;
            }
        }
    }

    public void removeUnit(int compartmentIndex)  {
        cargoArray.set(compartmentIndex, Optional.empty());
    }

    public ArrayList<Optional<LightGoodsType>> getGoods() {
        return cargoArray;
    }

    @Override
    public String toString() {
        return component_code + '\'' +
                ", maxCompartments=" + maxCompartments +
                ", cargoArray=" + cargoArray;
    }
}
