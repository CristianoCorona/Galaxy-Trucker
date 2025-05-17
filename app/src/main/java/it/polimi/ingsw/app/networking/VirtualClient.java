package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.player.PlayerColor;

public interface VirtualClient {
    // Common View functions RMI and Socket
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws Exception;
    void reportJoinedLobby(String nickname, PlayerColor color)throws Exception;
    void reportError(String error_message) throws Exception;
    void reportRejoinedLobby(String nickname) throws Exception;

    //assembling
    void reportPickedComponent(int component_id) throws Exception;
}
