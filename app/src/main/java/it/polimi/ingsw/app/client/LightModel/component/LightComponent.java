package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.*;
import it.polimi.ingsw.app.server.model.components.*;

import java.util.List;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BatteryComponent.class, name = "BatteryComponent"),
        @JsonSubTypes.Type(value = Cabin.class, name = "Cabin"),
        @JsonSubTypes.Type(value = Cannon.class, name = "Cannon"),
        @JsonSubTypes.Type(value = CargoHold.class, name = "CargoHold"),
        @JsonSubTypes.Type(value = DoubleCannon.class, name = "DoubleCannon"),
        @JsonSubTypes.Type(value = DoubleEngine.class, name = "DoubleEngine"),
        @JsonSubTypes.Type(value = Engine.class, name = "Engine"),
        @JsonSubTypes.Type(value = LifeSupportSystem.class, name = "LifeSupportSystem"),
        @JsonSubTypes.Type(value = ShieldGenerator.class, name = "ShieldGenerator"),
        @JsonSubTypes.Type(value = SpecialCargoHold.class, name = "SpecialCargoHold"),
        @JsonSubTypes.Type(value = StructuralModule.class, name = "StructuralModule"),
})
public abstract class LightComponent {
    private final String component_code;
    private int row;
    private int col;
    private Orientation orientation;
    private final LightConnector[] connection = new LightConnector[4]; // ea istance will be initialized later

    //cabin= crewmates, Cannon=power...
    private int primaryInfo;

    //might be null
    private List<LightGoodsType> goods;
    private List<LightType> type;



    public LightComponent(String component_code, LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        this.component_code = component_code;
        orientation = it.polimi.ingsw.app.server.model.components.Orientation.NORTH;
        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;
    }

    public LightConnector[] getConnector() {
        return connection;
    }

    public String getComponentCode() {
        return component_code;
    }

    public Orientation getOrientation() {
        return this.orientation;
    }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
    }

    public void setPrimaryInfo(int primaryInfo) {
        this.primaryInfo = primaryInfo;
    }

    public int getPrimaryInfo() {
        return primaryInfo;
    }

    public void addGoods(List<LightGoodsType> goods) {
        this.goods.addAll(goods);
    }

    public List<LightGoodsType> getGoods() {
        return goods;
    }

    public void addType(LightType type) {
        this.type.add(type);
    }

    public List<LightType> getType() {
        return type;
    }


}
