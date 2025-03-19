package it.polimi.ingsw.app.server.model.components;
import java.util.Optional;
import java.util.ArrayList;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cannon extends Component{
    protected float strength;

    public Cannon(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
        // strength will be set on placement
    }

    @Override
    public void checkLegal(ArrayList<ArrayList<Optional<Component>>> grid, int row, int col) throws IllegalPlacementExc, IllegalConnectionExc{
        int row_length = grid.size();
        int col_length = grid.get(0).size();

        // check cannon
        switch(this.orientation){
            case Orientation.NORTH:
                if(row > 0 && grid.get(row-1).get(col).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.WEST:
                if (col > 0 && grid.get(row).get(col-1).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.SOUTH:
                if(row < row_length && grid.get(row+1).get(col).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.EAST: 
                if (col < col_length && grid.get(row).get(col+1).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
        }

        super.checkLegal(grid, row, col);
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
