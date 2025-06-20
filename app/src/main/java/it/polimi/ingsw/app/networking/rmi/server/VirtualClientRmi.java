package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.File;
import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.Map;

public interface VirtualClientRmi extends Remote, VirtualClient{
    @Override
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws RemoteException;
    @Override
    void reportJoinedLobby(Map<String,PlayerColor> players)throws RemoteException;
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
    void reportPickedFromSideboard(int component_id, int index) throws RemoteException;
    @Override
    void reportDiscart(int component_id, PlayerColor color) throws RemoteException;
    @Override
    void reportDeckTaken(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportDeckAvailable(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws RemoteException;
    @Override
    void reportValidShips(Map<PlayerColor, Boolean> valid) throws RemoteException;
    @Override
    void updateContext(DTOContext context) throws RemoteException;
}
