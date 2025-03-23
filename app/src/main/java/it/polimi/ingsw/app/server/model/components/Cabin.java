package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cabin extends Component{
    private int num_crewmates;
    private Type type;

    public Cabin(Connector north, Connector west, Connector south, Connector east){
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
        num_crewmates =- tokill;
    }
}

