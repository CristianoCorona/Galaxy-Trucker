package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.Server;
import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;


import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class RmiServer extends Server implements VirtualServerRmi{

    public RmiServer() throws RemoteException {
        super();
        UnicastRemoteObject.exportObject(this,0);
    }

    public static void main(String[] args) throws RemoteException {
        final String serverName = "AdderServer";

        VirtualServerRmi server = new RmiServer();

        Registry registry = LocateRegistry.createRegistry((Integer.parseInt(args[0])));

        registry.rebind(serverName, server);

        System.out.println("RMI Server bound; registry on port: " + args[0]);
    }


}
