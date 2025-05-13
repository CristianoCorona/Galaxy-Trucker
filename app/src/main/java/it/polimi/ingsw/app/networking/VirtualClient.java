package it.polimi.ingsw.app.networking;

public interface VirtualClient {
    // Common View functions RMI and Socket
    void reportError(String error_message) throws Exception;
}
