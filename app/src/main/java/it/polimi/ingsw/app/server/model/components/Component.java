package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Map;
import it.polimi.ingsw.app.server.exceptions.*;

public abstract class Component{
    protected String component_code;
    protected int row;
    protected int col;
    protected Orientation orientation;
    protected final Connector[] connection = new Connector[4]; // ea istance will be initialized later

    public Component(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        this.orientation = orientation;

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
                if (row < ship.getGridRowLegth())
                    return ship.getFromGrid(row+1, col);
                else
                    throw new OutOfBoundsExc();
            case Orientation.EAST:
                if (col < ship.getGridColLegth())
                    return ship.getFromGrid(row, col+1);
                else
                    throw new OutOfBoundsExc();
        }
    }
                                                            
    public boolean checkLegal(Ship ship) { // note that i'm never out of bound
        // check up
        if (row > 0){
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent())
                if(!this.connection[0].checkConnector(this.getNeighbor(ship, Orientation.NORTH).get().connection[2]))
                    return false;
        }

        // check left
        if (col > 0){
            if (this.getNeighbor(ship, Orientation.WEST).isPresent())
                if(!this.connection[1].checkConnector(this.getNeighbor(ship, Orientation.WEST).get().connection[3]))
                    return false;
        }

        // check down
        if (row < ship.getGridRowLegth()){
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                if(!this.connection[2].checkConnector(this.getNeighbor(ship, Orientation.SOUTH).get().connection[0]))
                    return false;
        }

        // check right
        if (col < ship.getGridColLength()){
            if (this.getNeighbor(ship, Orientation.EAST).isPresent())
                if(!this.connection[3].checkConnector(this.getNeighbor(ship, Orientation.EAST).get().connection[1]))
                    return false;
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
        
        // up 
        if (this.connection[0].type != "SmoothSide"){
            if(row > 0 && !this.getNeighbor(ship, Orientation.NORTH).isPresent())
                count ++;
        }

        // left
        if (this.connection[1].type != "SmoothSide"){
            if(col > 0 && !this.getNeighbor(ship, Orientation.WEST).isPresent())
                count ++;
        }

        // down
        if (this.connection[2].type != "SmoothSide"){
            if(row < ship.getGridRowLegth() && !this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                count ++;
        }

        // right
        if (this.connection[3].type != "SmoothSide"){
            if(col < ship.getGridColLength() && !this.getNeighbor(ship, Orientation.EAST).isPresent())
                count ++;
        }

        return count;
    }

    public void insertCorrectShipDB(Map<String, ArrayList<Component>> components_map){
        if (!components_map.containsKey(this.component_code))
            components_map.put(this.component_code, new ArrayList<Component>()); // es: Array<Cannon> requires an uchecked cast.

        components_map.get(this.component_code).add(this);
        return;
    }

    public void removeCorrectShipDB(Map<String, ArrayList<Component>> components_map){
        ArrayList<Component> component_list = components_map.get(this.component_code);

        if (component_list != null) {
            int index = -1;

            for (int i = 0; i < component_list.size(); i++) {
                Component component = component_list.get(i);
                if (component == this) {
                    index = i;
                    break; 
                }
            }

            if (index != -1) 
                component_list.remove(index);

            if (component_list.isEmpty()) 
                components_map.remove(this.component_code);
        }        
        return;
    }

    public void setCStrength() throws MethodNotFoundExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public float getCStrength() throws MethodNotFoundExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public int getEStrength() throws MethodNotFoundExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public void setCrewmates(Type type, int num) throws MethodNotFoundExc, NoMoreSpaceExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public int getCrewmates() throws MethodNotFoundExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public Type getType() throws MethodNotFoundExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }

    public void killCrewmates(int tokill) throws MethodNotFoundExc, NoMoreToKillExc{
        throw new MethodNotFoundExc("This component doesnt implement this method");
    }
}
