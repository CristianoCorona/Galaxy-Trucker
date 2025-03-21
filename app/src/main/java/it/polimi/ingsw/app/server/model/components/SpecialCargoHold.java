package it.polimi.ingsw.app.server.model.components;

public class SpecialCargoHold extends CargoHold {

    // Constructor method
    public SpecialCargoHold(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code, int maxCompartments) {
        super(orientation, north, west, south, east, component_code, maxCompartments);
    }

    @Override
    public void addCargo(GoodsType cargo) {
        GoodsType[] cargoArray = getCargoArray();
        for (int i = 0; i < cargoArray.length; i++) {
            if (cargoArray[i] == null) {
                cargoArray[i] = cargo;
                return;
            }
        }
        throw new IllegalStateException("This special cargo is full!");
    }

}
