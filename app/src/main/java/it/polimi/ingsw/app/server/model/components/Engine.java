package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;
import java.util.Optional;
import java.util.ArrayList;

public class Engine extends Component{
    protected int strength;

    public Engine(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
        strength = 1; // already setted
    }

    @Override
    public void checkLegal(ArrayList<ArrayList<Optional<Component>>> grid, int row, int col) throws IllegalPlacementExc, IllegalConnectionExc{
        int row_length = grid.size();
        int col_length = grid.get(0).size();

        // Must be south
        if (this.orientation != Orientation.SOUTH)
            throw new IllegalPlacementExc("Invalid placement");

        // check up
        if (row > 0){
            if (grid.get(row + 1).get(col).isPresent()){
                try{
                    this.connection[0].checkConnector(grid.get(row + 1).get(col).get().connection[2]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check left
        if (col > 0){
            if (grid.get(row).get(col - 1).isPresent()){
                try{
                    this.connection[1].checkConnector(grid.get(row).get(col - 1).get().connection[3]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check down (must be empty)
        if (row < row_length){
            if (grid.get(row-1).get(col).isPresent()){
                throw new IllegalPlacementExc("Invalid placement");
            }
        }

        // check right
        if (col < col_length){
            if (grid.get(row).get(col + 1).isPresent()){
                try{
                    this.connection[3].checkConnector(grid.get(row).get(col + 1).get().connection[1]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }
    }

    @Override
    public int getEStrength(){
        return strength;
    }

}
