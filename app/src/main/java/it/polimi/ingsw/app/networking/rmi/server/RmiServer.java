package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.exceptions.GameAlreadyStartedExc;

import java.util.ArrayList;
import java.util.List;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi{
    final List<VirtualClientRmi> clients = new ArrayList<>();
    final Controller controller;

    public RmiServer() throws RemoteException {
        super();
        this.controller = new Controller();
    }

    public static void main(String[] args) throws RemoteException {
        final String serverName = "AdderServer";

        VirtualServerRmi server = new RmiServer();

        Registry registry = LocateRegistry.createRegistry(1234);

        registry.rebind(serverName, server);

        System.out.println("Server bound");
    }

    @Override
    public void connect(VirtualClientRmi client) throws RemoteException {
        synchronized (this.clients) {
            this.clients.add(client);
            System.out.println("Client connected");
        }
    }

    // here server methods (from VirtualServerRmi interface)
    @Override
    public void createGame(String gametype) throws IllegalArgumentException, GameAlreadyStartedExc {
       try {
           controller.createGame(gametype);
           // some method to show the creation of the new game.
           System.out.println("Game successflully created. If you want to play enter the game with ....");
       } 
       catch (Exception e) {
            // TODO notify only target client, but for testing all:

           for (VirtualClientRmi virtualClientRmi : clients) {
               try {
                   virtualClientRmi.reportError(e.getMessage());
               } 
               catch (RemoteException i) {
                   // idk, if unreachable maybe disconnect so remove player?
               }
           }
           
       } 
    }
}
