package it.polimi.ingsw.app.networking.socket.server;

import it.polimi.ingsw.app.networking.Server;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.networking.socket.client.VirtualServerSocket;
import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.exceptions.AlreadyFinishedExc;
import it.polimi.ingsw.app.server.exceptions.DeckAlreadyTakenExc;
import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.GameAlreadyStartedExc;
import it.polimi.ingsw.app.server.exceptions.HandEmptyExc;
import it.polimi.ingsw.app.server.exceptions.HandFullExc;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.exceptions.InvalidStateExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.exceptions.WrongItemExc;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SocketServer extends Server implements VirtualServerSocket{
    //final Controller controller;
    final ServerSocket listen_socket;
    final ArrayList<SocketClientHandler> clientsConnected = new ArrayList<>();
    //final HashMap<String, SocketClientHandler> nickToClient = new HashMap<>();
    //final HashMap<PlayerColor, String> colorToNick = new HashMap<>();
    //private PlayerColor hostColor;

    public SocketServer(ServerSocket listen_socket) {
        super();
        //this.controller = new Controller();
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


    /*
    @Override
    public void connect(VirtualClient client, String nickname) throws IOException {
        synchronized (clients) {
            if (clients.containsKey(nickname)) {
                client.reportError("Nickname Already Taken");
            } else {
                clients.put(nickname, client);
            }
        }
    }
    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws IOException, IllegalArgumentException, GameAlreadyStartedExc {
        try {
            synchronized (controller) {
                controller.createGame(gameType);
                controller.getGame().addPlayer(nickname, color);
                colorToNick.put(color, nickname);
                hostColor = color;
            }
            System.out.println("Game successfully created by "+nickname);

            for (VirtualClient client: clients.values()) {
                try {
                    client.reportGameCreationSuccessfull(gameType, nickname, color); 
                } 
                catch (IOException i) {
                    System.out.println("Errore comunicazione");
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws IOException, NoMoreSpaceExc, InvalidStateExc {
        try {
            synchronized (controller) {
                controller.getGame().addPlayer(nickname, color);
                colorToNick.put(color, nickname);
            }
            // some method to show the creation of the new game.
            System.out.println(nickname+" joined the game");
            //update success
            //create game for the player who just joined

            clients.get(nickname).reportGameCreationSuccessfull(controller.getGameType(), colorToNick.get(hostColor),hostColor);
            Map<String,PlayerColor> players = new HashMap<>();
            for(PlayerColor c : colorToNick.keySet()){ //reverse the map; clients might have only their nicks
                players.put(colorToNick.get(c),c);
            }

            for (VirtualClient client: clients.values()) {
                try {
                    client.reportJoinedLobby(players); 
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void rejoinGame(String nickname) throws IOException, IllegalArgumentException {
        try {
            synchronized (controller) {
                controller.getGame().restoreActivePlayer(nickname);
            }

            for (VirtualClient client: clients.values()) {
                try {
                    client.reportRejoinedLobby(nickname); 
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void startGame() throws IOException, InvalidStateExc {
        try {
            synchronized (controller) {
                if (controller.getGame().getCurr_state() != State.SET_UP)
                    throw new InvalidStateExc();

                if (State.SET_UP.canAdvance(controller.getGame()))
                    State.SET_UP.advanceAndStart(controller.getGame());
            }
            for (VirtualClient client: clients.values()) {
                try {
                    client.updateState(controller.getGame().getCurr_state()); 
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {

            for (VirtualClient client: clients.values()) {
                try {
                    client.reportError(e.getMessage());
                    // to all clients as i dont have a ref to the single client
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        }
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws IOException {
        String nickname = colorToNick.get(color);
        try {
            synchronized (controller) {
                controller.getGame().pickSecretComponent(color);
                Orientation orientation = controller.getGame().getPlayerFromColor(color).getCurrentPick().getOrientation();
                try {
                    int componentID = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
                    clients.get(nickname).reportPickedComponent(componentID, orientation);// single report does not concern other players
                } catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void pickSeenComponent(PlayerColor color, int idx) throws IOException {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException, InvalidSpaceExc, HandEmptyExc, WrongItemExc {
        int componentID;
        try {
            synchronized (controller) {
                componentID = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
                controller.getGame().weldComponent(color, x, y, orientation);
            }
            for (VirtualClient client: clients.values()) {
                try {
                    client.updateComponent(color, componentID, x, y, orientation);
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                String nickname = colorToNick.get(color);
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws IOException, HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc {
        String nickname = colorToNick.get(color);
        try {
            synchronized (controller) {
                Component component = controller.getGame().getPlayerFromColor(color).getCurrentPick();
                controller.getGame().componentToSideBoard(color);
                ;
                try {
                    int index = controller.getGame().getPlayerFromColor(color).getShip().getSideboard().indexOf(Optional.of(component));
                    clients.get(nickname).reportInsertionToSideboard(index); // single report does not concern other players
                } catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws IOException, EmptyExc, HandFullExc, AlreadyFinishedExc {
        String nickname = colorToNick.get(color);
        try {
            synchronized (controller) {
                int component_id = controller.getGame().getPlayerFromColor(color).getShip().getSideboard().get(index).get().getComponentID();
                controller.getGame().componentFromSideBoard(color, index);
                try {
                    clients.get(nickname).reportPickedFromSideboard(component_id, index); // single report does not concern other players
                } catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void discartComponent(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        String nickname = colorToNick.get(color);
        try {
            synchronized (controller) {
                int component_id = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
                controller.getGame().discardComponent(color);
                try {
                    clients.get(nickname).reportDiscart(component_id, color); // single report does not concern other players
                } catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void scryDeck(PlayerColor color, int index) throws IOException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
        try {
            synchronized (controller) {
                controller.getGame().scryPrepDeck(color, index);

                for (VirtualClient client : clients.values()) {
                    try {
                        client.reportDeckTaken(color, index);
                    } catch (IOException i) {
                        // TODO: Disconnect?
                    }
                }
            }
        } 
        catch (Exception e) {
            try {
                String nickname = colorToNick.get(color);
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void stopScrying(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        int index;
        try {
            synchronized (controller) {
                index = controller.getGame().getPlayerFromColor(color).getDeckIndex();
                controller.getGame().stopScrying(color);
            }
            for (VirtualClient client: clients.values()) {
                try {
                    client.reportDeckAvailable(color, index);
                } 
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        } 
        catch (Exception e) {
            try {
                String nickname = colorToNick.get(color);
                clients.get(nickname).reportError(e.getMessage());
            } 
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void placeRocket(PlayerColor color, int position) throws IOException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc {
        try {
            for (VirtualClient client: clients.values()) {
                try {
                    client.reportPlayerPlacedRocket(color, position);
                }
                catch (IOException i) {
                    // TODO: Disconnect?
                }
            }
        }
        catch (Exception e) {
            try {
                String nickname = colorToNick.get(color);
                clients.get(nickname).reportError(e.getMessage());
            }
            catch (IOException i) {
                // TODO: Disconnect?
            }
        }
    }

    @Override
    public void destroyComponent(PlayerColor color, int x, int y)
            throws IOException, EmptyExc, InvalidSpaceExc, AlreadyFinishedExc {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void drawCard(PlayerColor color) throws IOException {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void effect(PlayerColor color) throws IOException {
        // TODO Auto-generated method stub
        
    }
    */
}
