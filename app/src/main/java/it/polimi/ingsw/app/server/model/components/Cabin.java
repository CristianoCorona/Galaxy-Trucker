package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;

public class Cabin extends Component{
    private int num_crewmates;
    private Type type;

    public Cabin(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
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
    public void removeUnit(int tokill) throws NoMoreToKillExc{
        if (tokill > num_crewmates)
            throw new NoMoreToKillExc();
        num_crewmates =- tokill;
    }
}

