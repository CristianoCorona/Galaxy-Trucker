package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.networking.socket.server.VirtualClientSocket;
import it.polimi.ingsw.app.networking.socket.client.SocketServerHandler;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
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
        runCli();
    }

    @Override
    public void reportError(String error_message) throws IOException {
        System.err.println(error_message);
    }

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws IOException {
        // TODO: routine di update 
        System.out.println(hostColor+" Player "+host+" create a new game of type "+gameType);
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
    public void reportPickedComponent(int component_id) throws IOException {
        // TODO: routine di update 
        System.out.println("Component "+component_id+" picked and in your hand");
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException {
        // TODO: routine di update 
        System.out.println(color+" Player, placed "+componentID+" in coordinates: "+x+", "+y+" with orientation "+orientation);
    }
}
