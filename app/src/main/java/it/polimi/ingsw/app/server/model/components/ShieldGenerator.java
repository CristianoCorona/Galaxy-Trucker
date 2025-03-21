package it.polimi.ingsw.app.server.model.components;

public class ShieldGenerator extends Component{
    // NOTE: protected side are shield.orientation + the following Orientation rotating left
    public ShieldGenerator(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east);
        this.component_code = component_code;
    }
}
