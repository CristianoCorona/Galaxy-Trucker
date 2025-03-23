package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class Engine extends Component{
    protected int strength;

    public Engine(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        component_code = "Engine";
        strength = 1; // already setted
    }

    @Override
    public boolean checkLegal(Ship ship){
        // Must be south
        if (this.orientation != Orientation.SOUTH)
            return false;

        // check up
        try{
            if (this.getNeighbor(ship, Orientation.NORTH).isPresent())
                if (!this.connection[0].checkConnector(this.getNeighbor(ship, Orientation.NORTH).get().connection[2]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        // check left
        try{
            if (this.getNeighbor(ship, Orientation.WEST).isPresent())
                if (!this.connection[1].checkConnector(this.getNeighbor(ship, Orientation.WEST).get().connection[3]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        // check down (must be empty)
        try{
            if (this.getNeighbor(ship, Orientation.SOUTH).isPresent())
                return false;
        }
        catch (OutOfBoundsExc e){};

        // check right
        try{
            if (this.getNeighbor(ship, Orientation.EAST).isPresent())
                if (!this.connection[3].checkConnector(this.getNeighbor(ship, Orientation.EAST).get().connection[1]))
                    return false;
        }
        catch (OutOfBoundsExc e){};

        return true;
    }

    @Override
    public int getPrimaryInfo(){
        return strength;
    }

}
