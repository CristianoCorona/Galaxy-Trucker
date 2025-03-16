package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Map;
import it.polimi.ingsw.app.server.exceptions.*;
import jdk.internal.org.objectweb.asm.MethodTooLargeException;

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
                                                            
    public void checkLegal(Optional<Component>[][] grid, int row, int col) throws IllegalPlacementExe{
        int row_length = grid.length;
        int col_length = grid[0].length;

        // check up
        if (row > 0){
            if (grid[row + 1][col].isPresent()){
                try{
                    this.connection[0].checkConnector(grid[row + 1][col].get().connection[2]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check left
        if (col > 0){
            if (grid[row][col - 1].isPresent()){
                try{
                    this.connection[1].checkConnector(grid[row][col - 1].get().connection[3]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check down
        if (row < row_length){
            if (grid[row -1][col].isPresent()){
                try{
                    this.connection[2].checkConnector(grid[row - 1][col].get().connection[0]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check right
        if (col < col_length){
            if (grid[row][col + 1].isPresent()){
                try{
                    this.connection[3].checkConnector(grid[row][col + 1].get().connection[1]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }
    }

    public void rightRotate(){
        this.orientation.rightRotate();

        Connector auxiliar = this.connection[3];
        this.connection[3] = this.connection[2];
        this.connection[2] = this.connection[1];
        this.connection[1] = this.connection[0];
        this.connection[0] = auxiliar;
    }     
    public void leftRotate(){
        this.orientation.leftRotate();

        Connector auxiliar = this.connection[0];
        this.connection[0] = this.connection[1];
        this.connection[1] = this.connection[2];
        this.connection[2] = this.connection[3];
        this.connection[3] = auxiliar;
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

    public void setStrength() throws MethodNotFoundExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public float getCStrength() throws MethodNotFoundExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public int getEStrength() throws MethodNotFoundExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public void setCrewmates(Type type, int num) throws MethodNotFoundExe, NoMoreSpaceExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public int getCrewmates() throws MethodNotFoundExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public Type getType() throws MethodNotFoundExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }

    public void killCrewmates(int tokill) throws MethodNotFoundExe, NoMoreToKillExe{
        throw new MethodNotFoundExe("This component doesnt implement this method");
    }
}
