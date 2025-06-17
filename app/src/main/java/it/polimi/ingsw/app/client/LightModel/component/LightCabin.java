package it.polimi.ingsw.app.client.LightModel.component;

public class LightCabin extends LightComponent{
    private int num_crewmates;
    private LightType type;
    public LightCabin(LightConnector north, LightConnector west, LightConnector south, LightConnector east){
        super(north,west,south,east);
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
    }

    @Override
    public String toString() {
        if(type!=null)
            return  component_code + '\n' +
                 type + '\n'
                 + num_crewmates ;
        else return  component_code + '\n';
    }
}
