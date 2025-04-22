package it.polimi.ingsw.app.server.model.components;

import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class SpecialCargoHold extends CargoHold {
    @JsonCreator
    public SpecialCargoHold(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east, 
            @JsonProperty("maxCompartments") int maxCompartments
            ){
        super(north, west, south, east, maxCompartments);
        this.component_code = "SpecialCargoHold";
    }

    @Override
    public void setPrimaryInfo(int cargotype) throws NoMoreSpaceExc{
        for (int i = 0; i < cargoArray.size(); i++) {
            if (cargoArray.get(i).isEmpty()) {
                cargoArray.set(i, Optional.of(GoodsType.values()[cargotype]));
                return;
            }
        }
        throw new NoMoreSpaceExc();
    }

}
