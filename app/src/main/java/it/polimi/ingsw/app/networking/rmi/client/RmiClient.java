package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.GUI.app.ClientHolder;
import it.polimi.ingsw.app.client.TUI.states.Login;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.networking.Client;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class RmiClient extends Client implements VirtualClientRmi{

    public RmiClient(VirtualServerRmi server, String view_type) throws RemoteException {
        super();
        UnicastRemoteObject.exportObject(this, 0);
        super.server = server;
        if(view_type.equals("tui")){
            view = new Login(this);
        }
        else if(view_type.equals("gui")){
            view = new GUIview(this);
            ClientHolder.set(this);
        }
        else {
            throw new RuntimeException("Unrecognized view type");
        }
        viewQueue.add(()->view.start_view());
    }

    public static void main(String[] args) throws RemoteException, NotBoundException { //public void setUpClientServer (String nickname);
        final String serverName = "AdderServer";

        Registry registry = LocateRegistry.getRegistry(args[0], Integer.parseInt(args[1]));

        VirtualServerRmi server = (VirtualServerRmi) registry.lookup(serverName);
        Client client = new RmiClient(server,args[2]);
    }

    @Override
    public void reportError(String error) throws RemoteException {
        throw new RuntimeException(error);
    }
}

