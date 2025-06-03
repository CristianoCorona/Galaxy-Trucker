package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.File;

public interface VirtualClient {
    // Common View functions RMI and Socket
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws Exception;
    void reportJoinedLobby(String nickname, PlayerColor color)throws Exception;
    void reportError(String error_message) throws Exception;
    void reportRejoinedLobby(String nickname) throws Exception;


    void updateState(State newState) throws Exception;
    //assembling
    void reportPickedComponent(int component_id, Orientation orientation) throws Exception;
    void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws Exception;
    void reportInsertionToSideboard(int index) throws Exception; 
    void reportPickedFromSideboard(String component_code, int index) throws Exception;
    void reportDiscart(String component_code, PlayerColor color) throws Exception;
    void reportDeckTaken(PlayerColor color, int index) throws Exception;
    void reportDeckAvailable(PlayerColor color, int index) throws Exception;
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws Exception;
}
