package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LightCabin extends LightComponent{
    private int num_crewmates;
    private LightType type;

    public LightCabin(LightConnector[] conn) {
        super(-1,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Cab";
    }

    @JsonCreator
    public LightCabin(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") LightConnector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "Cab";
    }

    public void setPrimaryInfo(int type){
        if (LightType.values()[type] == LightType.HUMAN)
            num_crewmates = 2;
        else
            num_crewmates = 1;
        this.type = LightType.values()[type];
    }


    public int getPrimaryInfo(){
        return num_crewmates;
    }


    public LightType getType(){
        return type;
    }


    public void removeUnit(int tokill){
        num_crewmates -= tokill;
        if(num_crewmates==0){
            type = null;
        }
    }

    @Override
    public String toString() {
        if(num_crewmates!=0)
            return  component_code + '\n' +
                 type + '\n'
                 + num_crewmates ;
        else return  component_code + '\n';
    }
}
