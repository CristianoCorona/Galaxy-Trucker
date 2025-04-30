package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cannon extends Component{
    protected float strength;

    @JsonCreator
    public Cannon(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east
            ){
        super(north, west, south, east);
        component_code = "Cannon";
        strength = 1;
    }

    @Override
    public boolean checkLegal(Ship ship){
        // check cannon
        try{
            if (getNeighbor(ship, orientation).isPresent()) 
                return false;
        }
        catch(OutOfBoundsExc e){};

        return super.checkLegal(ship);
    }

    @Override
    public void setPrimaryInfo(int info){ // To set strenght on rotation.
        if (Orientation.values()[info] == Orientation.NORTH)
            strength = 1;
        else
            strength = (float) 0.5;
    } 

    @Override
    public int getPrimaryInfo(){
        float aux = strength*10; // Do not remove aux!
        int out = (int) aux;
        return out;
    }

    @Override
    public void rightRotate() {
        super.rightRotate();
        this.setPrimaryInfo(this.orientation.ordinal());
    }

    @Override
    public void leftRotate() {
        super.leftRotate();
        this.setPrimaryInfo(this.orientation.ordinal());
    }
}
