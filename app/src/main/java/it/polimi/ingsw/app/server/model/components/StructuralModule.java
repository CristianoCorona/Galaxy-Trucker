package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class StructuralModule extends Component{
    public StructuralModule(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        this.component_code = "StructuralModule";
    }
}
