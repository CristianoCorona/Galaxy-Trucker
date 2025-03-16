package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.*;

import java.lang.IllegalStateException;

import java.util.ArrayList;
import java.util.List;

public class CargoHold extends Component {

    private final int maxCompartments; // 2 or 3 compartments
    private List<GoodsType> cargoList; // List of goods (blue, green, yellow)

    // Constructor method
    public CargoHold(Orientation orientation, Connector north, Connector west, Connector south, Connector east, int maxCompartments) {
        super(orientation, north, west, south, east);
        if (maxCompartments < 2 || maxCompartments > 3) {
            throw new IllegalArgumentException("This cargo hold can only have 2 or 3 compartments!");
        }
        this.maxCompartments = maxCompartments;
        this.cargoList = new ArrayList<>();
    }

    // Adds item (only blue, green or yellow)
    public void addCargo(GoodsType cargo) {
        if (cargo != GoodsType.BLUE && cargo != GoodsType.GREEN && cargo != GoodsType.YELLOW) {
            throw new IllegalArgumentException("This cargo can only hold blue, green or yellow goods!");
        }
        if (cargoList.size() >= maxCompartments) {
            throw new IllegalStateException("This cargo hold is full!");
        }
        cargoList.add(cargo);
    }

    // Removes one item
    public void removeCargo(GoodsType cargo) {
        if (!cargoList.contains(cargo)) {
            throw new IllegalArgumentException("Item not present!");
        }
        cargoList.remove(cargo);
    }

    // Getter for cargoList
    public List<GoodsType> getCargoList() {
        return new ArrayList<>(cargoList); // Returns a copy
    }

    // Computes total credits
    public int computeCredits() {
        int totalCredits = 0;
        for (GoodsType cargo : cargoList) {
            totalCredits += cargo.getCreditValue();
        }
        return totalCredits;
    }

    @Override
    public void insertCorrectShipHandler(Ship target_ship, Component target_component) {

    }

    @Override
    public void removeCorrectShipHandler(Ship target_ship, Component target_component) {

    }
}




