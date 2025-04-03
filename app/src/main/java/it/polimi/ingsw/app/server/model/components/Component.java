package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import java.util.ArrayList;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.exceptions.*;

public abstract class Component{
    protected String component_code;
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
    }

    public String getComponentCode(){
        return component_code;
    }

    public void setPosition(int row, int col){
        this.row = row;
        this.col = col;
    }

    public Optional<Component> getNeighbor(Ship ship, Orientation orientation) throws OutOfBoundsExc{
        switch (orientation){
            case Orientation.NORTH:
                if (row > 0)
                    return ship.getFromGrid(row-1, col);
                else
                    throw new OutOfBoundsExc();
            case Orientation.WEST:
                if (col > 0)
                    return ship.getFromGrid(row, col-1);
                else
                    throw new OutOfBoundsExc();
            case Orientation.SOUTH:
                if (row < ship.getGridColLength()-1)
                    return ship.getFromGrid(row+1, col);
                else
                    throw new OutOfBoundsExc();
            default:
                if (col < ship.getGridRowLength()-1)
                    return ship.getFromGrid(row, col+1);
                else
                    throw new OutOfBoundsExc();
        }
    }
                                                            
    public boolean checkLegal(Ship ship) {
        int offset;
        int aux;
        // check up
        if(row > 0){
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent()){
                offset = (4 - this.orientation.ordinal()) % 4;
                aux = (6 - this.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(this.getNeighbor(ship, Orientation.NORTH).get().connection[aux]))
                    return false;
            }
        }

        // check left
        if(col > 0){
            if (this.getNeighbor(ship, Orientation.WEST).isPresent()){
                offset = (5 - this.orientation.ordinal()) % 4;
                aux = (7 - this.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(this.getNeighbor(ship, Orientation.WEST).get().connection[aux]))
                    return false;
            }
        }

        // check down
        if(row < ship.getGridRowLength()-1){
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent()){
                offset = (6 - this.orientation.ordinal()) % 4;
                aux = (4 - this.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(this.getNeighbor(ship, Orientation.SOUTH).get().connection[aux]))
                    return false;
            }
        }

        // check right
        if(col < ship.getGridColLength()-1){
            if (this.getNeighbor(ship, Orientation.EAST).isPresent()){
                offset = (7 - this.orientation.ordinal()) % 4;
                aux = (5 - this.orientation.ordinal()) % 4;
                if(!this.connection[offset].checkConnector(this.getNeighbor(ship, Orientation.EAST).get().connection[aux]))
                    return false;
            }
        }
        return true;
    }

    public void rightRotate(){
        orientation = orientation.rightRotate();

        Connector auxiliar = this.connection[3];
        this.connection[3] = this.connection[2];
        this.connection[2] = this.connection[1];
        this.connection[1] = this.connection[0];
        this.connection[0] = auxiliar;
    }     
    public void leftRotate(){
        orientation = orientation.leftRotate();

        Connector auxiliar = this.connection[0];
        this.connection[0] = this.connection[1];
        this.connection[1] = this.connection[2];
        this.connection[2] = this.connection[3];
        this.connection[3] = auxiliar;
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

    public boolean isConnected(Ship ship, Orientation tocheck){ //assuming checkLegal() has already been called
        int offset;
        switch(tocheck){
            case Orientation.NORTH:
                offset = (4 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return false;
                break;
            case Orientation.WEST:
                offset = (5 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return false;
                break;
            case Orientation.SOUTH:
                offset = (6 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return false;
                break;
            default:
                offset = (7 - this.orientation.ordinal()) % 4;
                if(this.connection[offset].getType() == "SmoothSide") return false;
                break;
        }
        return true;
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
}
