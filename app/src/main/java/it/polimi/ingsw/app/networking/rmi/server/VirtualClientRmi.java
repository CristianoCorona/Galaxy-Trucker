package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.VirtualClient;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualClientRmi extends Remote, VirtualClient{
    @Override
    void reportError(String error_message) throws RemoteException;
}
