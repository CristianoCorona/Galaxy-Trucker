package it.polimi.ingsw.app.networking.socket.server;

import it.polimi.ingsw.app.networking.Server;
import it.polimi.ingsw.app.networking.socket.client.VirtualServerSocket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class SocketServer extends Server implements VirtualServerSocket{
    final ServerSocket listen_socket;
    final ArrayList<SocketClientHandler> clientsConnected = new ArrayList<>();

    public SocketServer(ServerSocket listen_socket) {
        super();
        this.listen_socket = listen_socket;
    }

    private void runServer() throws IOException {
        Socket clientSocket = null;
        while ((clientSocket = this.listen_socket.accept()) != null) {
            InputStreamReader socketRx = new InputStreamReader(clientSocket.getInputStream());
            OutputStreamWriter socketTx = new OutputStreamWriter(clientSocket.getOutputStream());

            SocketClientHandler handler = new SocketClientHandler(
                    this,
                    new BufferedReader(socketRx),
                    new PrintWriter(socketTx)
                    );

            synchronized (clientsConnected) {
                clientsConnected.add(handler);
            }
            System.out.println("Client bound");
            new Thread(() -> {
                try {
                    handler.runVirtualClient();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

    public static void main(String[] args) {
        int port = Integer.parseInt(args[0]);
        try {
            ServerSocket listen_socket = new ServerSocket(port);
            System.out.println("Socket server listening on port " + listen_socket.getLocalPort());
            new SocketServer(listen_socket).runServer();
        } 
        catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
