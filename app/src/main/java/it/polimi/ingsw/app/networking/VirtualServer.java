package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;

public interface VirtualServer {
    // Common Model functions RMI and Socket
    void setNickName(String nickname) throws Exception;
    void createGame(String gameType, String nickname, PlayerColor color) throws Exception;
    void joinGame(String nickname, PlayerColor color) throws Exception;
    void rejoinGame(String nickname) throws Exception; //to handle disconnections

    void startGame() throws Exception;
    //Assembling
    void pickSecretComponent(PlayerColor color) throws Exception;
    void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws Exception;
    void componentToSideboard(PlayerColor color) throws Exception;
    void componentFromSideboard(PlayerColor color, int index) throws Exception;
    void discartComponent(PlayerColor color) throws Exception;
    void scryDeck(PlayerColor color, int index) throws Exception;
    void stopScrying(PlayerColor color) throws Exception;
    // TODO: fliphourglass
    void placeRocket(PlayerColor color, int position) throws Exception;
}
