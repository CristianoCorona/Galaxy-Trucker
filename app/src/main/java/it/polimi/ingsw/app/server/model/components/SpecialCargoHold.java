package it.polimi.ingsw.app.server.model.components;

import java.util.ArrayList;
import java.util.List;

public class SpecialCargoHold extends CargoHold {

    private final int maxCompartments; // 1 or 2 compartments
    private List<GoodsType> cargoList; // blue, green, yellow or red


    public SpecialCargoHold(Orientation orientation, Connector north, Connector west, Connector south, Connector east, int maxCompartments) {
        super(orientation, north, west, south, east, maxCompartments);
        if (maxCompartments < 1 || maxCompartments > 2) {
            throw new IllegalArgumentException("SpecialCargoHold can only have 1 or 2 compartments!");
        }
        this.maxCompartments = maxCompartments;
        this.cargoList = new ArrayList<>();
    }

    @Override
    public void addCargo(GoodsType cargo) {
        if (cargoList.size() >= maxCompartments) {
            throw new IllegalStateException("SpecialCargoHold is full!");
        }
        cargoList.add(cargo);
    }

    @Override
    public void insertCorrectShipHandler(Ship target_ship, Component target_component) {

    }
    @Override
    public void removeCorrectShipHandler(Ship target_ship, Component target_component) {

    }
}
