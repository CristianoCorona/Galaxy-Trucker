package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.exceptions.GameAlreadyStartedExc;
import it.polimi.ingsw.app.server.exceptions.InvalidStateExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServerRmi extends Remote, VirtualServer {
    // Specification of the interface
    @Override
    void connect(VirtualClientRmi client, String nickname) throws RemoteException,Exception;

    @Override
    void createGame(String gameType, String nickname, PlayerColor color) throws RemoteException,IllegalArgumentException, GameAlreadyStartedExc;

    @Override
    void joinGame(String nickname, PlayerColor color) throws RemoteException, NoMoreSpaceExc, InvalidStateExc;

    @Override
    void rejoinGame(String nickname) throws RemoteException, IllegalArgumentException;

    @Override
    void startGame() throws RemoteException, InvalidStateExc;

    //Assembling
    @Override
    void pickSecretComponent(PlayerColor color) throws RemoteException;
}
