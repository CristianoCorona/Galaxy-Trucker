package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

public class RmiClient extends UnicastRemoteObject implements VirtualClientRmi{
    final VirtualServerRmi server;
    // TODO need a class to connect to the mini model in the view...

    public RmiClient(VirtualServerRmi server) throws RemoteException {
        super();
        this.server = server;
        // here init mini model
    }

    public static void main(String[] args) throws RemoteException, NotBoundException {
        final String serverName = "AdderServer";

        Registry registry = LocateRegistry.getRegistry("localhost", 1234);

        VirtualServerRmi server = (VirtualServerRmi) registry.lookup(serverName);

        new RmiClient(server).run();
    }

    private void run() throws RemoteException {
        this.server.connect(this);
        this.runCli();
    }

    private void runCli() throws RemoteException {
        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.print("> ");
            switch (scanner.next()) {
                // TODO Different cases for different client actions
                
                case "create_game": // create_game gametype
                    server.createGame(scanner.nextLine());
                    break;
            }
        }
    }

    // here client methods (from VirtualClient interface)
    @Override
    public void reportError(String error) throws RemoteException {
        System.out.println("Error: " + error);
    }
    
}
