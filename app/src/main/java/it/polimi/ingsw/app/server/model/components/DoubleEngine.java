package it.polimi.ingsw.app.server.model.components;

public class DoubleEngine extends Engine{
    public DoubleEngine(Connector north, Connector west, Connector south, Connector east){
        super(north, west, south, east);
        this.component_code = "DoubleEngine";
        strength = 2; // already setted
    }
}
