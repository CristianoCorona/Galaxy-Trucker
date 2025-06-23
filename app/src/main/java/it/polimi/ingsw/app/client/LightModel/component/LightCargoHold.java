package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class LightCargoHold extends LightComponent{
    private final int maxCompartments; // 2 or 3 compartments
    protected ArrayList<Optional<LightGoodsType>> cargoArray;

    @JsonCreator
    public LightCargoHold(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn,
            @JsonProperty("maxCompartments") int maxCompartments
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        this.component_code = "Carg";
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
        StringBuilder sb = new StringBuilder();
        //1
        String code=component_code;
        sb.append(code).append("\n");
        //2
        String max=Integer.toString(maxCompartments);
        sb.append(max).append("\n");
        //3:goodslist
        String goods=cargoArray.stream().filter(Optional::isPresent).map(opt -> opt.get().name().substring(0,1)).collect(Collectors.joining());
        goods=(goods+"    ").substring(0,4);
        sb.append(goods);

        return sb.toString();

    }
}
