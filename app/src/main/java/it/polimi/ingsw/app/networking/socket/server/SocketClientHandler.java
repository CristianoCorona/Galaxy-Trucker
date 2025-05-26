package it.polimi.ingsw.app.networking.socket.server;

import it.polimi.ingsw.app.networking.socket.server.VirtualClientSocket;
import it.polimi.ingsw.app.server.controller.Controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class SocketClientHandler implements VirtualClientSocket{
    final Controller controller;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;

    public SocketClientHandler(Controller controller, SocketServer server, BufferedReader input, PrintWriter output) {
        this.controller = controller;
        this.server = server;
        this.input = input;
        this.output = output;
    }

    public void runVirtualClient() throws IOException {
        String line;

        while ((line = input.readLine()) != null) {
            switch (line) {

                default : System.err.println("[INVALID MESSAGE]");
            }

        }
    }
    
}
