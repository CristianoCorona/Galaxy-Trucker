package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.IllegalPlacementExe;

public abstract class Component{
    private String component_code;
    private Orientation orientation;
    private final Connector[] connection = new Connector[4]; // ea istance will be initialized later

    public Component(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        this.orientation = orientation;

        connection[1] = north;
        connection[2] = west;
        connection[3] = south;
        connection[4] = east;
    }
                                                            
    public abstract void checkLegal() throws IllegalPlacementExe;

    public void leftRotate(){}
    public void rightRotate(){} // no override

    public void insertCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square){}
    public void removeCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square){}
}
