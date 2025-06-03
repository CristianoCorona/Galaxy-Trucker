package it.polimi.ingsw.app.networking.socket.client;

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

public class SocketClient implements VirtualClientSocket{
    public String nickname;
    public PlayerColor myColor;
    public final SocketServerHandler server;
    private boolean nicknameSet = false;
     
    protected SocketClient(BufferedReader input, BufferedWriter output) { 
        this.server = new SocketServerHandler(this, input, output);
    }

    private void waitNicknameSet() {
        while (!nicknameSet) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void run() throws IOException {
        new Thread(() -> {
            try {
                server.runVirtualServer();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();

        waitNicknameSet();
        runCli();
    }

    private void runCli() {
        while (true) {
            Scanner scanner = new Scanner(System.in);

            PlayerColor color;
            int colorIndex;

            System.out.print("> ");
            switch (scanner.next()) {
                case "create_game":
                    String gameType = scanner.next();
                    colorIndex = Integer.parseInt(scanner.next());
                    if(colorIndex < 0 || colorIndex > 3){
                        System.err.println("Invalid color index");
                        break;
                    }
                    color = PlayerColor.values()[colorIndex];
                    try {
                        server.createGame(gameType, nickname, color);
                    } 
                    catch (IOException e) {
                        // TODO: disconnected?
                    }
                    break;
                case "join_game":
                    colorIndex = Integer.parseInt(scanner.next());
                    if(colorIndex < 0 || colorIndex > 3){
                        System.err.println("Invalid color index");
                        break;
                    }
                    color = PlayerColor.values()[colorIndex];
                    try {
                        server.joinGame(this.nickname, color);
                    }
                    catch (IOException e) {
                        // TODO: disconnected?
                    }
                    break;
                case "rejoin_game":
                        try {
                            server.rejoinGame(this.nickname);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "start_game":
                        try {
                            server.startGame();
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "pick_component":
                        try {
                            server.pickSecretComponent(this.myColor);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                        break;
                case "weld_component":
                        int x = scanner.nextInt();
                        int y = scanner.nextInt();
                        Orientation orientation = Orientation.NORTH; //TODO con il mini model leggeremo l'orientation della currentpick, aggiornata localmente a seguito di left e rightrotate
                        try {
                            server.weldComponent(myColor, x, y, orientation);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                        break;
                case "to_sideboard":
                        try {
                            server.componentToSideboard(myColor);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                        break;
                case "from_sideboard":
                    x = scanner.nextInt();
                        try {
                            server.componentFromSideboard(myColor, x);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "discart_component":
                        try {
                            server.discartComponent(myColor);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "scry_deck":
                    x = scanner.nextInt();
                        try {
                            server.scryDeck(myColor, x);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "stop_scrying":
                        try {
                            server.stopScrying(myColor);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
                case "place_rocket":
                    x = scanner.nextInt();
                        try {
                            server.placeRocket(myColor, x);
                        }
                        catch (IOException e) {
                            // TODO: disconnected?
                        }
                    break;
 

                default:
                    System.err.println("Invalid command, please try again");

            }
        }
    }

    public static void main(String[] args) throws IOException {
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        Socket serverSocket = new Socket(host, port);

        InputStreamReader socketRx = new InputStreamReader(serverSocket.getInputStream());
        OutputStreamWriter socketTx = new OutputStreamWriter(serverSocket.getOutputStream());

        new SocketClient(new BufferedReader(socketRx), new BufferedWriter(socketTx)).run();
    }

    @Override
    public void askNickName() throws IOException {
        System.out.println("What's your nickname?");
        Scanner sc = new Scanner(System.in);
        nickname = sc.nextLine();
            try {
                server.setNickName(nickname);
            } 
            catch (IOException e) {
                throw new RuntimeException(e);
            }
    }

    @Override
    public void reportSetNickNameSuccessfull(String nickname) throws IOException {
        System.out.println("Nickname saved");
        this.nickname = nickname;
        nicknameSet=true;
    }

    @Override
    public void reportError(String error_message) throws IOException {
        System.err.println(error_message);
    }

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws IOException {
        // TODO: routine di update 
        System.out.println(hostColor+" Player "+host+" create a new game of type "+gameType);
        this.myColor = hostColor;
    }

    @Override
    public void reportJoinedLobby(String nickname, PlayerColor color) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player "+nickname+" joined the game");
        this.myColor = color;
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws IOException {
        // TODO: routine di update 
        System.out.println(" Player "+nickname+" rejoined the game");
    } 

    @Override
    public void updateState(State newState) throws IOException {
        // TODO: routine di update 
        System.out.println("Transition to state "+ newState);
    }

    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws IOException {
        // TODO: routine di update 
        System.out.println("Component "+component_id+" picked and in your hand with orientation "+orientation);
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player, placed "+componentID+" in coordinates: "+x+", "+y+" with orientation "+orientation);
    }

    @Override
    public void reportInsertionToSideboard(int index) throws IOException {
        // TODO: routine di update 
        System.out.println("Component successfully inserted in sideboard position "+(index+1));
    }

    @Override
    public void reportPickedFromSideboard(String component_code, int index) throws IOException {
        // TODO: routine di update 
        System.out.println(component_code+" successfully picked from sideboard position "+(index+1));
    }

    @Override
    public void reportDiscart(String component_code, PlayerColor color) throws IOException {
        // TODO: routine di update 
        System.out.println(component_code+" successfully discarted by "+color+" Player");
    }

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player took deck in position "+index);
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player returned deck in position "+index);
    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player placed rocket in position "+position);
    }
}
