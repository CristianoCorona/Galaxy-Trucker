package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import java.lang.IllegalStateException;
import java.util.Arrays;


public class CargoHold extends Component {

    private final int maxCompartments; // 2 or 3 compartments
    protected GoodsType[] cargoArray;

    // Constructor method
    public CargoHold(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code, int maxCompartments) {
        super(orientation, north, west, south, east);
        this.maxCompartments = maxCompartments;
        this.cargoArray = new GoodsType[maxCompartments];
        this.component_code = component_code;
    }

    // Adds one item in first available compartment (only blue, green or yellow)
    @Override
    public void addCargo(GoodsType cargo) {
        if (cargo != GoodsType.BLUE && cargo != GoodsType.GREEN && cargo != GoodsType.YELLOW) {
            throw new IllegalArgumentException("This cargo can only hold blue, green or yellow goods!");
        }

        for (int i = 0; i < cargoArray.length; i++) {
            if (cargoArray[i] == null) { // Finds first empty compartment
                cargoArray[i] = cargo;
                return;
            }
        }
        throw new IllegalStateException("Cargo is already full!");
    }

    // removes item from a specific position
    @Override
    public void removeCargo(int compartmentIndex) {
        if (compartmentIndex < 0 || compartmentIndex >= maxCompartments) {
            throw new IllegalArgumentException("Invalid index: " + compartmentIndex);
        }
        if (cargoArray[compartmentIndex] == null) {
            throw new IllegalStateException("Compartment " + compartmentIndex + " already empty!");
        }
        cargoArray[compartmentIndex] = null; // Empties the compartment
    }

    // Getter
    @Override
    public GoodsType[] getCargoArray() {
        return cargoArray;
    }


    //Arrays.copyOf(cargoArray, cargoArray.length)     returns a copy



    @Override
    public int computeCredits() {
        int total = 0;
        for (GoodsType cargo : cargoArray) {
            if (cargo != null) {
                total += cargo.getCreditValue();
            }
        }
        return total;
    }

}




