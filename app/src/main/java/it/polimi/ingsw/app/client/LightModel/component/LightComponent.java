package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.*;
import it.polimi.ingsw.app.server.model.components.Orientation;

import java.util.List;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = LightBattery.class, name = "BatteryComponent"),
        @JsonSubTypes.Type(value = LightCabin.class, name = "Cabin"),
        @JsonSubTypes.Type(value = LightCannon.class, name = "Cannon"),
        @JsonSubTypes.Type(value = LightCargoHold.class, name = "CargoHold"),
        @JsonSubTypes.Type(value = LightDoubleCannon.class, name = "DoubleCannon"),
        @JsonSubTypes.Type(value = LightDoubleEngine.class, name = "DoubleEngine"),
        @JsonSubTypes.Type(value = LightEngine.class, name = "Engine"),
        @JsonSubTypes.Type(value = LightLifeSupport.class, name = "LifeSupportSystem"),
        @JsonSubTypes.Type(value = LightShield.class, name = "ShieldGenerator"),
        @JsonSubTypes.Type(value = LightSpecialCargo.class, name = "SpecialCargoHold"),
        @JsonSubTypes.Type(value = LightStructuralModule.class, name = "StructuralModule"),
})
public abstract class LightComponent {
    protected String component_code;
    protected int row;
    protected int col;
    protected LightOrientation orientation;
    protected final LightConnector[] connection = new LightConnector[4]; // ea istance will be initialized later

    //cabin= crewmates, Cannon=power...
    //protected int primaryInfo;

    //might be null
//    private List<LightGoodsType> goods;
//    private List<LightType> type;



    public LightComponent(LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        orientation= LightOrientation.NORTH;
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

    public LightOrientation getOrientation() {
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

    public void setOrientation(LightOrientation orientation) {
        this.orientation = orientation;
    }

//    public void setPrimaryInfo(int primaryInfo) {
//        this.primaryInfo = primaryInfo;
//    }

//    public int getPrimaryInfo() {
//        return primaryInfo;
//    }



}
