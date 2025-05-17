package it.polimi.ingsw.app.server.model.components;

import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class SpecialCargoHold extends CargoHold {
    public SpecialCargoHold (Connector north, Connector west, Connector south,Connector east,int maxCompartments) {
        super(north, west, south, east,maxCompartments);
        component_code = "SpecialCargoHold";
    }

    @JsonCreator
    public SpecialCargoHold(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn,
            @JsonProperty("maxCompartments") int maxCompartments
    ) {
        super(componentID,conn[0], conn[1], conn[2], conn[3],maxCompartments);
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
