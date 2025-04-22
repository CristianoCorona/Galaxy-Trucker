package it.polimi.ingsw.app.server.model.components;

import java.util.ArrayList;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class CargoHold extends Component {

    private final int maxCompartments; // 2 or 3 compartments
    protected ArrayList<Optional<GoodsType>> cargoArray;

    @JsonCreator
    public CargoHold(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east, 
            @JsonProperty("maxCompartments") int maxCompartments
           ){
        super(north, west, south, east);
        this.maxCompartments = maxCompartments;
        this.cargoArray = new ArrayList<>(maxCompartments);
        for(int i = 0; i < maxCompartments; i++)
            cargoArray.add(Optional.empty());
        this.component_code = "CargoHold";
    }

    // Adds one item in first available compartment 
    @Override
    public void setPrimaryInfo(int cargotype) throws NoMoreSpaceExc{
        if (GoodsType.values()[cargotype] == GoodsType.RED)
            throw new IllegalArgumentException("This cargo can only hold blue, green or yellow goods!");

        for (int i = 0; i < cargoArray.size(); i++) {
            if (cargoArray.get(i).isEmpty()) { // Finds first empty compartment
                cargoArray.set(i, Optional.of(GoodsType.values()[cargotype]));
                return;
            }
        }
        throw new NoMoreSpaceExc();
    }

    @Override
    public void removeUnit(int compartmentIndex) throws NoMoreToRemoveExc{
        if (compartmentIndex < 0 || compartmentIndex >= maxCompartments) {
            throw new IllegalArgumentException("Invalid index: " + compartmentIndex);
        }
        if (cargoArray.get(compartmentIndex).isEmpty()) {
            throw new NoMoreToRemoveExc();
        }
        cargoArray.set(compartmentIndex, Optional.empty());
    }

    @Override
    public ArrayList<Optional<GoodsType>> getCargoArray() {
        return cargoArray;
    }

    @Override
    public int getPrimaryInfo() {
        int total = 0;
        for (int i=0; i<cargoArray.size(); i++) {
            if (cargoArray.get(i).isPresent())
                total += cargoArray.get(i).get().getCreditValue();
        }
        return total;
    }

}




