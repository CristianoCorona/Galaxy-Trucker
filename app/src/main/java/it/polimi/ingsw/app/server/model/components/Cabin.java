package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cabin extends Component{
    private int num_crewmates;
    private Type type;

    @JsonCreator
    public Cabin(
            @JsonProperty("connection[0]") Connector north, 
            @JsonProperty("connection[1]") Connector west, 
            @JsonProperty("connection[2]") Connector south, 
            @JsonProperty("connection[3]") Connector east
            ){
        super(north, west, south, east);
        component_code = "Cabin";
    }

    @Override
    public void setPrimaryInfo(int type){
        if (Type.values()[type] == Type.HUMAN)
            num_crewmates = 2;
        else
            num_crewmates = 1;

        this.type = Type.values()[type];
    }

    @Override
    public int getPrimaryInfo(){
        return num_crewmates;
    }

    @Override
    public Type getType(){
        return type;
    }

    @Override
    public void removeUnit(int tokill) throws NoMoreToRemoveExc{
        if (tokill > num_crewmates)
            throw new NoMoreToRemoveExc();
        num_crewmates -= tokill;
    }
}

