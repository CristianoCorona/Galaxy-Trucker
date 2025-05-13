package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.exceptions.GameAlreadyStartedExc;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServerRmi extends Remote, VirtualServer{
    // Specification of the interface
    void connect(VirtualClientRmi client) throws RemoteException;

    @Override
    void createGame(String gametype) throws IllegalArgumentException, GameAlreadyStartedExc;
}
