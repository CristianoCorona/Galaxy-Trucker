package it.polimi.ingsw.app.server.model.components;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.server.model.components.connectors.*;

public class StructuralModule extends Component{
    public StructuralModule(Connector north,Connector west,Connector south,Connector east){
        super(north,west,south,east);
        this.component_code = "StructuralModule";
    }

    @JsonCreator
    public StructuralModule(
            @JsonProperty("componentID") int componentID,
            @JsonProperty("connection") Connector[] conn
            ){
        super(componentID,conn[0],conn[1],conn[2],conn[3]);
        this.component_code = "StructuralModule";
    }
}
