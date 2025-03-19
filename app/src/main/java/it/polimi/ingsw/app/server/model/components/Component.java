package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Map;
import it.polimi.ingsw.app.server.exceptions.*;

public abstract class Component{
    protected String component_code;
    protected Orientation orientation;
    protected final Connector[] connection = new Connector[4]; // ea istance will be initialized later

    public Component(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        this.orientation = orientation;

        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;
    }
                                                            
    public void checkLegal(ArrayList<ArrayList<Optional<Component>>> grid, int row, int col) throws IllegalPlacementExc, IllegalConnectionExc{
        int row_length = grid.size();
        int col_length = grid.get(0).size();

        // check up
        if (row > 0){
            if (grid.get(row+1).get(col).isPresent()){
                try{
                    this.connection[0].checkConnector(grid.get(row+1).get(col).get().connection[2]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check left
        if (col > 0){
            if (grid.get(row).get(col-1).isPresent()){
                try{
                    this.connection[1].checkConnector(grid.get(row).get(col-1).get().connection[3]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check down
        if (row < row_length){
            if (grid.get(row-1).get(col).isPresent()){
                try{
                    this.connection[2].checkConnector(grid.get(row-1).get(col).get().connection[0]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check right
        if (col < col_length){
            if (grid.get(row).get(col+1).isPresent()){
                try{
                    this.connection[3].checkConnector(grid.get(row).get(col+1).get().connection[1]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }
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

    public int countExposedConnectors(ArrayList<ArrayList<Optional<Component>>>grid, int row, int col){
        int count = 0;
        int row_length = grid.size();
        int col_length = grid.get(0).size();
        
        // up 
        if (this.connection[0].type != "SmoothSide"){
            if(row > 0 && !grid.get(row-1).get(col).isPresent())
                count ++;
        }

        // left
        if (this.connection[1].type != "SmoothSide"){
            if(col > 0 && !grid.get(row).get(col-1).isPresent())
                count ++;
        }

        // down
        if (this.connection[2].type != "SmoothSide"){
            if(row < row_length && !grid.get(row+1).get(col).isPresent())
                count ++;
        }

        // right
        if (this.connection[3].type != "SmoothSide"){
            if(col < col_length && !grid.get(row).get(col+1).isPresent())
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
