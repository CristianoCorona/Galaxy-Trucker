package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class StructuralModule extends Component{
    public StructuralModule(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(north, west, south, east);
        this.component_code = component_code;
    }
}
