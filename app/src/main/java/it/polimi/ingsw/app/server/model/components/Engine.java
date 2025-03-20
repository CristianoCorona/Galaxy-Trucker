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
    public void checkLegal(Ship ship) throws IllegalPlacementExc, IllegalConnectionExc{
        // Must be south
        if (this.orientation != Orientation.SOUTH)
            throw new IllegalPlacementExc("Invalid placement");

        // check up
        if (row > 0){
            if (ship.getFromGrid(row + 1, col).isPresent()){
                try{
                    this.connection[0].checkConnector(ship.getFromGrid(row + 1, col).get().connection[2]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check left
        if (col > 0){
            if (ship.getFromGrid(row, col - 1).isPresent()){
                try{
                    this.connection[1].checkConnector(ship.getFromGrid(row, col - 1).get().connection[3]);
                }
                catch(IllegalConnectionExc e){
                    throw new IllegalConnectionExc("Invalid connection");
                }
            }
        }

        // check down (must be empty)
        if (row < ship.getGridRowLength()){
            if (ship.getFromGrid(row-1, col).isPresent()){
                throw new IllegalPlacementExc("Invalid placement");
            }
        }

        // check right
        if (col < ship.getGridColLength()){
            if (ship.getFromGrid(row, col + 1).isPresent()){
                try{
                    this.connection[3].checkConnector(ship.getFromGrid(row, col + 1).get().connection[1]);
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
