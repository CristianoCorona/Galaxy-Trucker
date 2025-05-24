package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class ShieldGenerator extends Component{
    // NOTE: protected side are shield.orientation + the following Orientation rotating left
    public ShieldGenerator (Connector north, Connector west, Connector south,Connector east){
        super(north, west, south, east);
        component_code = "ShieldGenerator";
    }

    @JsonCreator
    public ShieldGenerator(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn
    ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        component_code = "ShieldGenerator";
    }
}
