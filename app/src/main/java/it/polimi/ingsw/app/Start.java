package it.polimi.ingsw.app;

import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.rmi.client.RmiClient;
import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import it.polimi.ingsw.app.networking.rmi.server.RmiServer;
//import it.polimi.ingsw.app.networking.socket.client.SocketClient; TODO decommenta
//import it.polimi.ingsw.app.networking.socket.server.SocketServer; TODO decommenta
import it.polimi.ingsw.app.networking.socket.client.SocketClient;
import it.polimi.ingsw.app.networking.socket.server.SocketServer;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;

public class Start {
    public static void main(String[] args) {
        String[] temp;
        if(args[0].equals("server")){ //jar _name_ServerJar_ server RmiRegistryPort SocketServerPort (view_type)
            try {
                temp =  Arrays.copyOfRange(args, 1, args.length);
                args = temp;
                RmiServer.main(args);
                temp =  Arrays.copyOfRange(args, 1, args.length);
                args = temp;
                SocketServer.main(args);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
        else if(args[0].equals("client")){
            //jar _name_ClientJar_ rmi ServerIP RmiRegistryPort view_type
            if(args[1].equals("rmi")){
                try {
                    temp =  Arrays.copyOfRange(args, 2, args.length);
                    args = temp;
                    RmiClient.main(args);
                } catch (RemoteException | NotBoundException e) {
                    throw new RuntimeException(e);
                }
            }
            else if(args[1].equals("socket")){//jar _name_ClientJar_ socket ServerIP SocketServerPort view_type
                try {
                    temp = Arrays.copyOfRange(args, 2, args.length);
                    args = temp;
                    SocketClient.main(args);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        else{
            System.out.println("Invalid arguments");
            System.exit(-1);
        }
    }

}
