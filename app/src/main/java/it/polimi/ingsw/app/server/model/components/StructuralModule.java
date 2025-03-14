package it.polimi.ingsw.app.server.model.components;

public class StructuralModule extends Component{
    public StructuralModule(Orientation orientation, Connector north, Connector west, Connector south, Connector east){
        super(orientation, north, west, south, east);
    }

    @Override
    public void insertCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square) {
        return;
    }

    @Override
    public void removeCorrectShipHandler(ShipBoardHandeler target_ship_h, Square target_square) {
        return;
    }
}
