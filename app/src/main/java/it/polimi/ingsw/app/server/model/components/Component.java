package it.polimi.ingsw.app.server.model.components;
import it.polimi.ingsw.app.server.exceptions.*;

public abstract class Component{
    protected String component_code;
    protected Orientation orientation;
    protected final Connector[] connection = new Connector[4]; // ea istance will be initialized later

    public Component(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        this.orientation = orientation;

        connection[0] = north;
        connection[1] = west;
        connection[2] = south;
        connection[3] = east;
    }
                                                            
    public void checkLegal(Square[][] grid, int line, int col) throws IllegalPlacementExe{
        int line_length = grid.length;
        int col_length = grid[0].length;

        // check up
        if (line > 0){
            if (grid[line + 1][col].opt_component.isPresent()){
                try{
                    this.connection[0].checkConnector(grid[line + 1][col].opt_component.get().connection[2]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check left
        if (col > 0){
            if (grid[line][col - 1].opt_component.isPresent()){
                try{
                    this.connection[1].checkConnector(grid[line][col - 1].opt_component.get().connection[3]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check down
        if (line < line_length){
            if (grid[line -1][col].opt_component.isPresent()){
                try{
                    this.connection[2].checkConnector(grid[line - 1][col].opt_component.get().connection[0]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }

        // check right
        if (col < col_length){
            if (grid[line][col + 1].opt_component.isPresent()){
                try{
                    this.connection[3].checkConnector(grid[line][col + 1].opt_component.get().connection[1]);
                }
                catch(IllegalConnectionExe e){
                    throw new IllegalPlacementExe("Invalid placement");
                }
            }
        }
    }

    public void rightRotate(){
        this.orientation.rightRotate();

        Connector auxiliar = this.connection[3];
        this.connection[3] = this.connection[2];
        this.connection[2] = this.connection[1];
        this.connection[1] = this.connection[0];
        this.connection[0] = auxiliar;
    }     
    public void leftRotate(){
        this.orientation.leftRotate();

        Connector auxiliar = this.connection[0];
        this.connection[0] = this.connection[1];
        this.connection[1] = this.connection[2];
        this.connection[2] = this.connection[3];
        this.connection[3] = auxiliar;
    }

    public abstract void insertCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square);
    public abstract void removeCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square);
}
