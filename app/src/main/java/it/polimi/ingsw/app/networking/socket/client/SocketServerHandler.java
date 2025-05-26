package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.networking.socket.client.VirtualServerSocket;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class SocketServerHandler implements VirtualServerSocket{
    final SocketClient client;
    final BufferedReader input;
    final PrintWriter output;

    public SocketServerHandler(SocketClient client, BufferedReader input, BufferedWriter output) {
        this.client = client;
        this.input = input;
        this.output = new PrintWriter(output);
    }

    // comunicazione dal server al client
    public void runVirtualServer() throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            switch (line) {
                default : System.err.println("[INVALID MESSAGE]");
            }
        }
    }

}
