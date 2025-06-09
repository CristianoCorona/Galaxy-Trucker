package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.networking.Client;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class RmiClient extends Client implements VirtualClientRmi{

    public RmiClient(VirtualServerRmi server) throws RemoteException {
        super();
        UnicastRemoteObject.exportObject(this, 0);
        super.server = server;
    }

    public static void main(String[] args) throws RemoteException, NotBoundException { //public void setUpClientServer (String nickname);
        final String serverName = "AdderServer";

        Registry registry = LocateRegistry.getRegistry(args[0], Integer.parseInt(args[1]));

        VirtualServerRmi server = (VirtualServerRmi) registry.lookup(serverName);

    }

}

