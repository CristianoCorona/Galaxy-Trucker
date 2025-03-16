package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cannon extends Component{
    protected float strength;

    public Cannon(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
        // strength will be set on placement
    }

    @Override
    public void checkLegal(Optional<Component>[][] grid, int row, int col) throws IllegalPlacementExe{
        int row_length = grid.length;
        int col_length = grid[0].length;

        // check cannon
        switch(this.orientation){
            case Orientation.NORTH:
                if(row > 0 && grid[row-1][col].isPresent())
                    throw new IllegalPlacementExe("Invalid placement");
                break;
            case Orientation.WEST:
                if (col > 0 && grid[row][col-1].isPresent())
                    throw new IllegalPlacementExe("Invalid placement");
                break;
            case Orientation.SOUTH:
                if(row < row_length && grid[row+1][col].isPresent())
                    throw new IllegalPlacementExe("Invalid placement");
                break;
            case Orientation.EAST: 
                if (col < col_length && grid[row][col+1].isPresent())
                    throw new IllegalPlacementExe("Invalid placement");
                break;
        }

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
            if (grid[row-1][col].isPresent()){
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

    @Override
    public void setCStrength(){ // To set strength when placed
        // Assuming orientation aligned with direction of the cannon.
        if (this.orientation == Orientation.NORTH)
            strength = 1;
        else
            strength = (float) 0.5;
    } 

    @Override
    public float getCStrength(){
        return strength;
    }
}
