package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.List;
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
    @Override
    void initScryDecks(List<List<String>> scryDecks) throws IOException;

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
    void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws RemoteException;
    @Override
    void reportDeckTaken(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportDeckAvailable(PlayerColor color, int index) throws RemoteException;
    @Override
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws RemoteException;
    // Validation
    @Override
    void reportValidShips(Map<PlayerColor, Boolean> valid) throws RemoteException;
    @Override
    void fillWithHumans() throws RemoteException;

    //PreparingFlight
    @Override
    void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws RemoteException;
    @Override
    void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws RemoteException;

    // Flight
    @Override
    void updateContext(DTOContext context) throws RemoteException;
    // Cards
    @Override
    void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws RemoteException;
    @Override
    void reportImprovedCriterion(PlayerColor color, int result) throws RemoteException;
    @Override
    void updateRocketPositions(Map<PlayerColor, Integer[]> rocketPositions) throws RemoteException;
    @Override
    void updateCredits(Map<PlayerColor, Integer> credits) throws RemoteException;
    @Override
    void updatePlayers(List<PlayerColor> players) throws RemoteException;
    @Override
    void updateHitComponents(Map<PlayerColor, Integer[]> hitComponents) throws RemoteException;
    @Override
    void reportShipSafe(Map<PlayerColor, Boolean> shipSafes) throws RemoteException;
}
