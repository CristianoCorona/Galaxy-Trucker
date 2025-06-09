package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.socket.server.SocketServer;
import it.polimi.ingsw.app.networking.socket.server.VirtualClientSocket;
import it.polimi.ingsw.app.networking.socket.client.SocketServerHandler;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class SocketClient extends Client implements VirtualClientSocket{
    SocketServerHandler serverHandler;

    protected SocketClient(BufferedReader input, BufferedWriter output) {
        super();
        serverHandler = new SocketServerHandler(this, input, output);
        super.server = serverHandler;

    }

    private void run() throws IOException {
        new Thread(() -> {
            try {
                serverHandler.runVirtualServer();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }



    public static void main(String[] args) throws IOException {
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        Socket serverSocket = new Socket(host, port);

        InputStreamReader socketRx = new InputStreamReader(serverSocket.getInputStream());
        OutputStreamWriter socketTx = new OutputStreamWriter(serverSocket.getOutputStream());

        new SocketClient(new BufferedReader(socketRx), new BufferedWriter(socketTx)).run();
    }
}
