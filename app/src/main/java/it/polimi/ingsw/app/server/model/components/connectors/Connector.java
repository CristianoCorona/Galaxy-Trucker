package it.polimi.ingsw.app.server.model.components.connectors;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Objects;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = OnePipe.class, name = "OnePipe"),
    @JsonSubTypes.Type(value = TwoPipe.class, name = "TwoPipe"),
    @JsonSubTypes.Type(value = UniversalPipe.class, name = "UniversalPipe"),
    @JsonSubTypes.Type(value = SmoothSide.class, name = "SmoothSide")
})

public abstract class Connector{
    protected String type;
    public abstract boolean checkConnector(Connector otherConnector);
    
    public String getType(){
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Connector connector = (Connector) o;
        return Objects.equals(type, connector.type);
    }
}
