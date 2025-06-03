package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.File;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualClientRmi extends Remote, VirtualClient{
    @Override
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws RemoteException;
    @Override
    void reportJoinedLobby(String nickname, PlayerColor color)throws RemoteException;
    @Override
    void reportRejoinedLobby(String nickname) throws RemoteException;
    @Override
    void reportError(String error_message) throws RemoteException;


    @Override
    void updateState(State newState) throws RemoteException;
    //Assembling
    @Override
    void reportPickedComponent(int component_id, Orientation orientation) throws RemoteException;
    @Override
    void updateComponent(PlayerColor color,int componentID, int x, int y, Orientation orientation) throws RemoteException;
    @Override
    void reportInsertionToSideboard(int index) throws RemoteException;
    @Override
    void reportPickedFromSideboard(String component_code, int index) throws RemoteException;
    @Override
    void reportDiscart(String component_code, PlayerColor color) throws RemoteException;
    @Override
    void reportDeckTaken(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportDeckAvailable(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws RemoteException;
}
