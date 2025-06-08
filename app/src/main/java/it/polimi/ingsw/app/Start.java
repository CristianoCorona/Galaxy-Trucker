package it.polimi.ingsw.app;

import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.rmi.client.RmiClient;
import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import it.polimi.ingsw.app.networking.rmi.server.RmiServer;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Start {
    public static void main(String[] args) {
        if(args[0].equals("server")){ //jar _name_ server port
            try {
                RmiServer.main(args);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
        else if(args[0].equals("client")){
            if(args[1].equals("rmi")){
                try {
                    //RmiClient.main(args);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        }

    }

}
