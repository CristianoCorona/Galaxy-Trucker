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
    public void setCrewmates(Type type, int num) throws NoMoreSpaceExc{
        if (type == Type.HUMAN){
            if (num > 2)
                throw new NoMoreSpaceExc("Maximum of 2 humans");
            else
                num_crewmates = num;
        }
        else{
            if (num > 1)
                throw new NoMoreSpaceExc("Maximum of 1 alien");
            else
                num_crewmates = num;
        }
        this.type = type;
    }

    @Override
    public int getCrewmates(){
        return num_crewmates;
    }

    @Override
    public Type getType(){
        return type;
    }

    @Override
    public void killCrewmates(int tokill) throws NoMoreToKillExc{
        if (tokill > num_crewmates)
            throw new NoMoreToKillExc("You can't kill that many here");
        num_crewmates =- tokill;
    }
}

