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
    public boolean checkLegal(Ship ship){
        // Must be south
        if (this.orientation != Orientation.SOUTH)
            return false;

        // check up
        if (row > 0){
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent())
                   if (!this.connection[0].checkConnector(this.getNeighbor(ship, Orientation.NORTH).get().connection[2]))
                       return false;
        }

        // check left
        if (col > 0){
            if (this.getNeighbor(ship, Orientation.WEST).isPresent())
                    if (!this.connection[1].checkConnector(this.getNeighbor(ship, Orientation.WEST).get().connection[3]))
                        return false;
        }

        // check down (must be empty)
        if (row < ship.getGridRowLength()){
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                return false;
        }

        // check right
        if (col < ship.getGridColLength()){
            if (this.getNeighbor(ship, Orientation.EAST).isPresent())
                    if (!this.connection[3].checkConnector(this.getNeighbor(ship, Orientation.EAST).get().connection[1]))
                        return false;
        }

        return true;
    }

    @Override
    public int getPrimaryInfo(){
        return strength;
    }

}
