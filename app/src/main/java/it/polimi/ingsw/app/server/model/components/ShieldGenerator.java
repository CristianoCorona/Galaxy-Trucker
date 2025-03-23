package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class ShieldGenerator extends Component{
    // NOTE: protected side are shield.orientation + the following Orientation rotating left
    public ShieldGenerator(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        component_code = "ShieldGenerator";
    }
}
