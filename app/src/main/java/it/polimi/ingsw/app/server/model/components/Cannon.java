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
    public void checkLegal(Ship ship) throws IllegalPlacementExc, IllegalConnectionExc{
        // check cannon
        switch(this.orientation){
            case Orientation.NORTH:
                if(row > 0 && ship.getFromGrid(row-1, col).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.WEST:
                if (col > 0 && ship.getFromGrid(row, col-1).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.SOUTH:
                if(row < ship.getGridRowLength() && ship.getFromGrid(row+1, col).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
            case Orientation.EAST: 
                if (col < ship.getGridColLength() && ship.getFromGrid(row, col+1).isPresent())
                    throw new IllegalPlacementExc("Invalid placement");
                break;
        }

        super.checkLegal(ship, row, col);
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
