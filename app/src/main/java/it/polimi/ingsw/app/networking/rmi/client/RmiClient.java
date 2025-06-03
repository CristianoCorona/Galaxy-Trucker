package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RmiClient extends UnicastRemoteObject implements VirtualClientRmi{
    final VirtualServerRmi server;
    String nickname; //TODO: dobbiamo capire quando e come chiederlo al giocatore
    PlayerColor myColor; //TODO AUX field; will be in the mini model (actually protected in abstract Client)
    ModelUpdater modelUpdater = new ModelUpdater();

    //View view = GUI/TUI (settata a costruttore chiamato nella classe Start leggendo da terminale) TODO

    ExecutorService threadPool = Executors.newCachedThreadPool();

    public RmiClient(VirtualServerRmi server) throws RemoteException {
        super();
        this.server = server;
        // here init mini model
    }

    public static void main(String[] args) throws RemoteException, NotBoundException { //public void setUpClientServer (String nickname);
        final String serverName = "AdderServer";

        Registry registry = LocateRegistry.getRegistry(args[0], Integer.parseInt(args[1]));

        VirtualServerRmi server = (VirtualServerRmi) registry.lookup(serverName);

        new RmiClient(server).run();
    }

    private void run() throws RemoteException {
        System.out.println("What's your nickname?");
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

    // here client methods (from VirtualClient interface)
    @Override
    public void reportError(String error) throws RemoteException {
        //TODO: chiamata metodo della View (la GUI mostrerà l'errore in maniera figa->forse ha senso passare da remoto l'errore e non solo la stringa per usare polimorfismo nel mostrarsi? )
        System.out.println("Error: " + error);
    }

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RemoteException {
        modelUpdater.reportGameCreationSuccessfull(gameType, host, hostColor);
        //TODO: chiamata alla view per routine di stampa
    }

    @Override
    public void reportJoinedLobby(String nickname, PlayerColor color) throws RemoteException {
        modelUpdater.reportJoinedLobby(nickname, color);
        //
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RemoteException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    //ASSEMBLING
    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws RemoteException {
        modelUpdater.reportPickedComponent(component_id, orientation);
        //
    }

    @Override
    public void updateState(State newState) throws RemoteException {
        modelUpdater.updateState(newState);
        //TODO update state per la view (da capire se integrare nella routine di stampa)
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws RemoteException{
        modelUpdater.updateComponent(color, componentID, x, y, orientation);
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RemoteException{
        modelUpdater.reportInsertionToSideboard(index);
    }

    @Override
    public void reportPickedFromSideboard(String component_code, int index) throws RemoteException{ 
        modelUpdater.reportPickedFromSideboard(component_code,index);
    }

    @Override
    public void reportDiscart(String component_code, PlayerColor color) throws RemoteException {
        modelUpdater.reportDiscart(component_code);
        System.out.println(color+" Player, Discarted "+component_code+" from hand");
    }

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws RemoteException {
        System.out.println(color+" Player took deck in position "+index);
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws RemoteException {
        System.out.println(color+" Player returned deck in position "+(index+1));
    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws RemoteException {
        modelUpdater.reportPlayerPlacedRocket(color, position);
    }

}

