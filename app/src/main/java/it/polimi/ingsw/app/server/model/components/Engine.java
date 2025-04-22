package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class Engine extends Component{
    protected int strength;

    @JsonCreator
    public Engine(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east
            ){
        super(north, west, south, east);
        component_code = "Engine";
        strength = 1; // already setted
    }

    @Override
    public boolean checkLegal(Ship ship){
        // Must be south
        if (this.orientation != Orientation.NORTH)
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
