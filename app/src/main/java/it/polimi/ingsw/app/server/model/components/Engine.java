package it.polimi.ingsw.app.server.model.components;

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
        if (row < ship.getGridRowLength()-1 && this.getNeighbor(ship, Orientation.SOUTH).isPresent()) 
            return false;

        return super.checkLegal(ship);
    }

    @Override
    public int getPrimaryInfo(){
        return strength;
    }

}
