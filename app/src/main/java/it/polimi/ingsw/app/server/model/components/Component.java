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
                if (row < ship.getGridRowLength())
                    return ship.getFromGrid(row+1, col);
                else
                    throw new OutOfBoundsExc();
            default:
                if (col < ship.getGridColLength())
                    return ship.getFromGrid(row, col+1);
                else
                    throw new OutOfBoundsExc();
        }
    }
                                                            
    public boolean checkLegal(Ship ship) { 
        // check up
        try{
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent())
                if(!this.connection[0].checkConnector(this.getNeighbor(ship, Orientation.NORTH).get().connection[2]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        // check left
        try{
            if (this.getNeighbor(ship, Orientation.WEST).isPresent())
                if(!this.connection[1].checkConnector(this.getNeighbor(ship, Orientation.WEST).get().connection[3]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        // check down
        try{
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                if(!this.connection[2].checkConnector(this.getNeighbor(ship, Orientation.SOUTH).get().connection[0]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        // check right
        try{
            if (this.getNeighbor(ship, Orientation.EAST).isPresent())
                if(!this.connection[3].checkConnector(this.getNeighbor(ship, Orientation.EAST).get().connection[1]))
                    return false;
        }
        catch (OutOfBoundsExc e){};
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
        
        // up 
        if (this.connection[0].getType() != "SmoothSide"){
            try{
                if(!this.getNeighbor(ship, Orientation.NORTH).isPresent())
                    count ++;
            }
            catch(OutOfBoundsExc e){};
        }

        // left
        if (this.connection[1].getType() != "SmoothSide"){
            try{
                if(!this.getNeighbor(ship, Orientation.WEST).isPresent())
                    count ++;
            }
            catch(OutOfBoundsExc e){};
        }

        // down
        if (this.connection[2].getType() != "SmoothSide"){
            try{
                if(!this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                    count ++;
            }
            catch(OutOfBoundsExc e){};
        }

        // right
        if (this.connection[3].getType() != "SmoothSide"){
            try{
                if(!this.getNeighbor(ship, Orientation.EAST).isPresent())
                    count ++;
            }
            catch(OutOfBoundsExc e){};
        }

        return count;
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
