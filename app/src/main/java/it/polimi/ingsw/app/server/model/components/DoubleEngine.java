package it.polimi.ingsw.app.server.model.components;

public class DoubleEngine extends Engine{
    public DoubleEngine(Orientation orientation, Connector north, Connector west, Connector south, Connector east, String component_code){
        super(orientation, north, west, south, east, component_code);
        strength = 2; // already setted
    }
}
