package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;

public class Engine extends Component{
    protected int strength;

    public Engine (Connector north, Connector west, Connector south,Connector east){
        super(north, west, south, east);
        component_code = "Engine";
        strength = 1;
    }

    @JsonCreator
    public Engine(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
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
