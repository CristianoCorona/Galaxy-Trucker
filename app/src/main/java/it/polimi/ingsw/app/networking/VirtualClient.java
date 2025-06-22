package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public interface VirtualClient {
    // Common View functions RMI and Socket
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws IOException;
    void reportJoinedLobby(Map<String,PlayerColor> players)throws IOException;
    void reportError(String error_message) throws IOException;
    void reportRejoinedLobby(String nickname) throws IOException;


    void updateState(State newState) throws IOException;
    //assembling
    void reportPickedComponent(int component_id, Orientation orientation) throws IOException;
    void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException;
    void reportInsertionToSideboard(int index) throws IOException; 
    void reportPickedFromSideboard(int component_id, int index) throws IOException;
    void reportDiscart(int component_id, PlayerColor color) throws IOException;
    void reportDeckTaken(PlayerColor color, int index) throws IOException;
    void reportDeckAvailable(PlayerColor color, int index) throws IOException;
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws IOException;

    //Validation
    void reportValidShips(Map<PlayerColor,Boolean> valid) throws IOException;

    //Flight
    void updateContext(DTOContext context) throws IOException;

    //Cards
    void reportBasicCriterion(HashMap<PlayerColor, Integer> criterionResult) throws IOException;
}
