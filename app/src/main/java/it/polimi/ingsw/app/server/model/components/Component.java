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

    public void rightRotate(){
        this.orientation.rightRotate();

        // TO DO: rotate connections references
        Connector auxiliar = this.connection[3];
        this.connection[3] = this.connection[2];
        this.connection[2] = this.connection[1];
        this.connection[1] = this.connection[0];
        this.connection[0] = auxiliar;
    }     
    public void leftRotate(){
        this.orientation.leftRotate();

        // TO DO: rotate connections references
        Connector auxiliar = this.connection[0];
        this.connection[0] = this.connection[1];
        this.connection[1] = this.connection[2];
        this.connection[2] = this.connection[3];
        this.connection[3] = auxiliar;
    }

    public void insertCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square){}
    public void removeCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square){}
}
