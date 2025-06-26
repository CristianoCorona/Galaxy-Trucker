package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.client.GUI.GUIview;
import it.polimi.ingsw.app.client.GUI.app.ClientHolder;
import it.polimi.ingsw.app.client.TUI.states.Login;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.socket.server.VirtualClientSocket;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

public class SocketClient extends Client implements VirtualClientSocket{
    SocketServerHandler serverHandler;

    protected SocketClient(BufferedReader input, BufferedWriter output, String view_type) {
        super();
        serverHandler = new SocketServerHandler(this, input, output);
        super.server = serverHandler;

        if(view_type.equals("tui")){
            view = new Login(this);
        }
        else if(view_type.equals("gui")){
            ClientHolder.set(this);
            view = new GUIview(this);
        }
        else {
            throw new RuntimeException("Unrecognized view type");
        }
        new Thread(() -> {
            try {
                serverHandler.runVirtualServer();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
        view.start_view();
    }

    public static void main(String[] args) throws IOException {
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        Socket serverSocket = new Socket(host, port);

        InputStreamReader socketRx = new InputStreamReader(serverSocket.getInputStream());
        OutputStreamWriter socketTx = new OutputStreamWriter(serverSocket.getOutputStream());

        new SocketClient(new BufferedReader(socketRx), new BufferedWriter(socketTx), args[2]);
        //cant because its void cannot convert to Client

    }
}
