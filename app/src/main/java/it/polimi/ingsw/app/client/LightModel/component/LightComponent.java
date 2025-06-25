package it.polimi.ingsw.app.client.LightModel.component;

import it.polimi.ingsw.app.client.LightModel.player.LightShip;
import it.polimi.ingsw.app.server.exceptions.MethodNotFoundExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;

import com.fasterxml.jackson.annotation.*;
import it.polimi.ingsw.app.server.model.player.Ship;

import java.util.ArrayList;
import java.util.Optional;

import java.util.ArrayList;
import java.util.Optional;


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
    protected int componentID;
    protected int row;
    protected int col;
    protected Orientation orientation;
    protected final LightConnector[] connection = new LightConnector[4]; // ea istance will be initialized later

    public LightComponent(int componentID,LightConnector north, LightConnector west, LightConnector south, LightConnector east) {
        orientation= Orientation.NORTH;
        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;

        this.componentID =  componentID;
    }

    public LightConnector[] getConnector() {
        return connection;
    }

    public String getComponentCode() {
        return component_code;
    }

    public int getComponentID() { return componentID; }

    public Orientation getOrientation() {
        return this.orientation;
    }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public Optional<LightComponent> getNeighbor(LightShip ship, Orientation orientation){
        switch (orientation){
            case Orientation.NORTH:
                if (row > 0)
                    return ship.getFromGrid(row-1, col);
                else
                    break;
            case Orientation.WEST:
                if (col > 0)
                    return ship.getFromGrid(row, col-1);
                else
                    break;
            case Orientation.SOUTH:
                if (row < ship.getGridColLength()-1)
                    return ship.getFromGrid(row+1, col);
                else
                    break;
            default: //case EAST
                if (col < ship.getGridRowLength()-1)
                    return ship.getFromGrid(row, col+1);
                else
                    break;
        }
        return Optional.empty(); //if you are asking for an out of the grid neighbor you get an empty optional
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

    public int getPrimaryInfo() throws MethodNotFoundExc {
        throw new MethodNotFoundExc();
    }

    public void setPrimaryInfo(int type) throws MethodNotFoundExc, NoMoreSpaceExc {
        throw new MethodNotFoundExc();
    }

    public void removeUnit(int to_remove) throws MethodNotFoundExc, NoMoreToRemoveExc {
        throw new MethodNotFoundExc();
    }

    public LightType getType() {
        return null;
    }

    public ArrayList<Optional<LightGoodsType>> getGoods() {
        return null;
    }

    public int getRotationAngle(){  //need in GUI
        return switch(orientation){
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
        };

    }
}
