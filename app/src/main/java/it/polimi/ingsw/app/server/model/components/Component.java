package it.polimi.ingsw.app.server.model.components;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.exceptions.*;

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

public abstract class Component{
    protected String component_code;
    protected int componentID;
    protected int row;
    protected int col;
    protected Orientation orientation;
    protected final Connector[] connection = new Connector[4]; // ea istance will be initialized later

    public Component(Connector north, Connector west, Connector south, Connector east){
        orientation = Orientation.NORTH;

        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;

        componentID=-10; //not from Json (maybe for testing purpose)
    }
    public Component(int ComponentID, Connector north, Connector west, Connector south, Connector east){
        orientation = Orientation.NORTH;

        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;

        componentID = ComponentID;
    }

    public String getComponentCode(){
        return component_code;
    }

    public int getComponentID(){ return componentID;}

    public Orientation getOrientation(){
        return this.orientation;
    }

    public void setPosition(int row, int col){
        this.row = row;
        this.col = col;
    }

    public Optional<Component> getNeighbor(Ship ship, Orientation orientation){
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
                                                            
    public boolean checkLegal(Ship ship) {
        int offset;
        int aux;
        // check up
        Component neigh;
        if(row > 0){
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent()){
                neigh=this.getNeighbor(ship,Orientation.NORTH).get();
                offset = (4 - this.orientation.ordinal()) % 4;
                aux = (6 - neigh.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(neigh.connection[aux]))
                    return false;
            }
        }

        // check left
        if(col > 0){
            if (this.getNeighbor(ship, Orientation.WEST).isPresent()){
                neigh=this.getNeighbor(ship,Orientation.WEST).get();
                offset = (5 - this.orientation.ordinal()) % 4;
                aux = (7 - neigh.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(neigh.connection[aux]))
                    return false;
            }
        }

        // check down
        if(row < ship.getGridColLength()-1){
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent()){
                neigh=this.getNeighbor(ship,Orientation.SOUTH).get();
                offset = (6 - this.orientation.ordinal()) % 4;
                aux = (4 - neigh.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(neigh.connection[aux]))
                    return false;
            }
        }

        // check right
        if(col < ship.getGridRowLength()-1){
            if (this.getNeighbor(ship, Orientation.EAST).isPresent()){
                neigh=this.getNeighbor(ship,Orientation.EAST).get();
                offset = (7 - this.orientation.ordinal()) % 4;
                aux = (5 - neigh.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(neigh.connection[aux]))
                    return false;
            }
        }
        return true;
    }

    public void rightRotate(){
        orientation = orientation.rightRotate();
    }     
    public void leftRotate(){
        orientation = orientation.leftRotate();
    }

    public int countExposedConnectors(Ship ship){
        int count = 0;

        int offset = (4 - this.orientation.ordinal()) % 4;
        // up 
        if (this.connection[offset].getType() != "SmoothSide"){
            if(row > 0){
                if(!this.getNeighbor(ship, Orientation.NORTH).isPresent())
                    count ++;
            }
        }

        offset = (5 - this.orientation.ordinal()) % 4;
        // left
        if (this.connection[offset].getType() != "SmoothSide"){
            if(col > 0){
                if(!this.getNeighbor(ship, Orientation.WEST).isPresent())
                    count ++;
            }
        }

        offset = (6 - this.orientation.ordinal()) % 4;
        // down
        if (this.connection[offset].getType() != "SmoothSide"){
            if(row < ship.getGridRowLength()){
                if(!this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                    count ++;
            }
        }

        offset = (7 - this.orientation.ordinal()) % 4;
        // right
        if (this.connection[offset].getType() != "SmoothSide"){
            if(col < ship.getGridColLength()){
                if(!this.getNeighbor(ship, Orientation.EAST).isPresent())
                    count ++;
            }
        }

        return count;
    }

    public boolean isSmoothSide(Orientation tocheck){ //assuming checkLegal() has already been called
        int offset;
        switch(tocheck){
            case Orientation.NORTH:
                offset = (4 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return true;
                break;
            case Orientation.WEST:
                offset = (5 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return true;
                break;
            case Orientation.SOUTH:
                offset = (6 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return true;
                break;
            default:
                offset = (7 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return true;
                break;
        }
        return false;
    }

    public int getPrimaryInfo() throws MethodNotFoundExc{
        throw new MethodNotFoundExc();
    }

    public void setPrimaryInfo(int type) throws MethodNotFoundExc, NoMoreSpaceExc{
        throw new MethodNotFoundExc();
    }

    public void removeUnit(int to_remove) throws MethodNotFoundExc, NoMoreToRemoveExc{
        throw new MethodNotFoundExc();
    }

    public Type getType() throws MethodNotFoundExc{
        throw new MethodNotFoundExc();
    }

    public ArrayList<Optional<GoodsType>> getCargoArray() throws MethodNotFoundExc{
        throw new MethodNotFoundExc();
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Component component = (Component) o;
        return row == component.row && col == component.col && Objects.equals(component_code, component.component_code) && orientation == component.orientation && Objects.deepEquals(connection, component.connection);
    }

}
