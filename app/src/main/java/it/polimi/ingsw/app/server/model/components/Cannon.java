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
    public boolean checkLegal(Ship ship){
        // check cannon
        switch(this.orientation){
            case Orientation.NORTH:
                if(row > 0 && this.getneighbor(ship, Orientation.NORTH).isPresent())
                    return false;
                break;
            case Orientation.WEST:
                if (col > 0 && this.getNeighbor(ship, Orientation.WEST).isPresent())
                    return false;
                break;
            case Orientation.SOUTH:
                if(row < ship.getGridRowLength() && this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                    return false;
                break;
            case Orientation.EAST: 
                if (col < ship.getGridColLength() && this.getNeighbour(ship, Orientation.EAST).isPresent())
                    return false;
                break;
        }

        super.checkLegal(ship, row, col);
    }

    @Override
    public void setPrimaryInfo(int info){ // To set strength when placed
        // Assuming orientation aligned with direction of the cannon.
        if (Orientation.values()[info] == Orientation.NORTH)
            strength = 1;
        else
            strength = (float) 0.5;
    } 

    @Override
    public int getPrimaryInfo(){
        int out = (int) strength*10;
        return out;
    }
}
