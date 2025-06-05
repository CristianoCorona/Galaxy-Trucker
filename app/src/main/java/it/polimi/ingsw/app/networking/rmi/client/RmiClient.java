package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

public class RmiClient extends Client implements VirtualClientRmi{
    private final VirtualServerRmi server;
    private BlockingQueue<Runnable> serverQueue = new LinkedBlockingQueue<>();
    private Thread serverThread;


    ExecutorService threadPool = Executors.newCachedThreadPool();

    public RmiClient(VirtualServerRmi server) throws RemoteException {
        UnicastRemoteObject.exportObject(this, 0);
        this.server = server;
        serverThread = new Thread(()->{
            while(true) {
                try{
                    serverQueue.take().run();
                }
                catch (InterruptedException e) {
                    serverThread.interrupt();
                }
            }
        });
        serverThread.start();
    }
    @Override
    public void setNickName(String nickname) throws RemoteException,IllegalArgumentException{
        try {
            this.server.connect(this, nickname);
            super.nickname = nickname;
        }
        catch(Exception e) {
            //myView.displayException(e);
        }
    }


    //TODO: il working thread è anche lato view; quando viene rilevata un'azione dell'utente che necessita del server, il working thread invocherà il metodo dedicato sul client; in realtà anche lato rmi c'è un thread per parlare col server (voglio continuare a ricevere gli update)
    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws RemoteException {
        serverQueue.add(()-> {
            try {
                server.createGame(gameType, nickname, color);
                myColor = color;
            } catch (Exception e) {
                System.err.println(e.getMessage());//myView.displayException(e);
            }
        });
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws Exception {
        serverQueue.add(()-> {
            try {
                server.joinGame(nickname, color);
                myColor = color;
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void rejoinGame(String nickname) throws Exception {
        serverQueue.add(()-> {
            try {
                server.rejoinGame(nickname);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void startGame() throws Exception {
        serverQueue.add(()-> {
            try {
                server.startGame();
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws Exception {
        serverQueue.add(()-> {
            try {
                server.pickSecretComponent(myColor);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws Exception {
        serverQueue.add(()-> {
            try {
                server.weldComponent(myColor, x, y, orientation);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws Exception {
        serverQueue.add(()-> {
            try {
                server.componentToSideboard(myColor);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws Exception {
        serverQueue.add(()-> {
            try {
                server.componentFromSideboard(myColor, index);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void discartComponent(PlayerColor color) throws Exception {
        serverQueue.add(()-> {
            try {
                server.discartComponent(myColor);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void scryDeck(PlayerColor color, int index) throws Exception {
        serverQueue.add(()-> {
            try {
                server.scryDeck(myColor, index);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void stopScrying(PlayerColor color) throws Exception {
        serverQueue.add(()-> {
            try {
                server.stopScrying(myColor);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void placeRocket(PlayerColor color, int position) throws Exception {
        serverQueue.add(()-> {
            try {
                server.placeRocket(myColor, position);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        });
    }

    public static void main(String[] args) throws RemoteException, NotBoundException { //public void setUpClientServer (String nickname);
        final String serverName = "AdderServer";

        Registry registry = LocateRegistry.getRegistry(args[0], Integer.parseInt(args[1]));

        VirtualServerRmi server = (VirtualServerRmi) registry.lookup(serverName);

        new RmiClient(server).run();
    }

    private void run() throws RemoteException {
        System.out.println("What's your nickname?"); //view.render()
        Scanner sc = new Scanner(System.in);
        nickname = sc.nextLine();
        try {
            this.server.connect(this, nickname);
        }
        catch(Exception e) {
            System.err.println(e.getMessage());
            run(); //view.NicknameTaken()
        }
        this.runCli(); //TODO view.run()
    }

    private void runCli() throws RemoteException {
        while (true) {
            Scanner scanner = new Scanner(System.in);
            String gameType;
            int colorIndex;
            PlayerColor color;
            int x,y,componentID;
            Orientation orientation;

            System.out.print("> ");
            switch (scanner.next()) {
                // TODO Different cases for different client actions
                case "create_game": // create_game gametype
                    gameType = scanner.next();
                    colorIndex = Integer.parseInt(scanner.next());
                    if(colorIndex < 0 || colorIndex > 3){
                        System.err.println("Invalid color index");
                        break;
                    }
                    color = PlayerColor.values()[colorIndex];
                    //client.createGame(...);
                    threadPool.submit(()->{
                    try {
                        server.createGame(gameType,nickname,color);
                        myColor = color;
                    }
                     catch (Exception e) {
                        System.err.println(e.getMessage());
                }});
                    break;
                case "join_game":
                    colorIndex = Integer.parseInt(scanner.next());
                    if(colorIndex < 0 || colorIndex > 3){
                        System.err.println("Invalid color index");
                        break;
                    }
                    color = PlayerColor.values()[colorIndex];
                    threadPool.submit(()->{
                        try {
                            server.joinGame(nickname,color);
                            myColor = color;
                        }
                        catch (Exception e) {
                            System.err.println(e.getMessage());
                        }});
                    break;
                case "rejoin_game":
                    threadPool.submit(()->{
                        try {
                            server.rejoinGame(nickname);
                        }
                        catch (Exception e) {
                            System.err.println(e.getMessage());
                        }});
                    break;
                case "start_game":
                    threadPool.submit(()->{
                        try {
                            server.startGame();
                        }
                        catch (Exception e) {
                            System.err.println(e.getMessage());
                        }});
                    break;
                case "pick_component":
                    threadPool.submit(()->{
                        try {
                            server.pickSecretComponent(myColor);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }});
                        break;
                case "weld_component":
                    x = scanner.nextInt();
                    y = scanner.nextInt();
                    orientation = Orientation.NORTH; //TODO con il mini model leggeremo l'orientation della currentpick, aggiornata localmente a seguito di left e rightrotate
                    threadPool.submit(()->{
                        try {
                            server.weldComponent(myColor,x,y,orientation);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                case "to_sideboard":
                    threadPool.submit(()->{
                        try {
                            server.componentToSideboard(myColor);
                        }
                        catch (Exception e) {
                            System.err.println(e.getMessage());
                        }
                    });
                    break;
                case "from_sideboard":
                    x = scanner.nextInt();
                    threadPool.submit(()->{
                        try {
                            server.componentFromSideboard(myColor, x);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                case "discart_component":
                    threadPool.submit(()->{
                        try {
                            server.discartComponent(myColor);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                case "scry_deck":
                    x = scanner.nextInt();
                    threadPool.submit(()->{
                        try {
                            server.scryDeck(myColor, x);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                case "stop_scrying":
                    threadPool.submit(()->{
                        try {
                            server.stopScrying(myColor);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                case "place_rocket":
                    x = scanner.nextInt();
                    threadPool.submit(()->{
                        try {
                            server.placeRocket(myColor, x);
                        }
                        catch (Exception e) {
                            System.err.println( e.getMessage());
                        }
                    });
                    break;
                default: System.err.println("Comando invalido");
            }
        }
    }

}

