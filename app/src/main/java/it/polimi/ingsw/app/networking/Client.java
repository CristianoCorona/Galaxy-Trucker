package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.rmi.client.RmiClient;
import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public abstract class Client implements VirtualClient, VirtualServer {
    protected String nickname;
    protected PlayerColor myColor;
    protected ModelUpdater modelUpdater = new ModelUpdater();
    protected View view; //GUI/TUI (settata a costruttore chiamato nella classe Start leggendo da terminale) TODO
    protected Thread updaterThread;
    protected BlockingQueue<Runnable> updaterQueue = new LinkedBlockingQueue<>();
    protected final BlockingQueue<Runnable> serverQueue = new LinkedBlockingQueue<>();
    protected Thread serverThread;
    protected VirtualServer server;

    public Client() {
        updaterThread = new Thread(()->{
                while(true) {
                    try{
                    updaterQueue.take().run();
                }
                catch (InterruptedException e) {
                    updaterThread.interrupt();
                }
            }
        });
        updaterThread.start();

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
    public void connect(VirtualClient client, String nickname) throws IOException,IllegalArgumentException{
        try {
            this.server.connect(this, nickname);
            this.nickname = nickname;
        }
        catch(IOException e) {
            view.displayException(e);
        }
    }


    //TODO: il working thread è anche lato view; quando viene rilevata un'azione dell'utente che necessita del server, il working thread invocherà il metodo dedicato sul client; in realtà anche lato rmi c'è un thread per parlare col server (voglio continuare a ricevere gli update)
    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.createGame(gameType, nickname, color);
                myColor = color;
            } catch (IOException e) {
                view.displayException(e);
            }
        });
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.joinGame(nickname, color);
                myColor = color;
            } catch (IOException e) {
                view.displayException(e);
            }
        });
    }

    @Override
    public void rejoinGame(String nickname) throws IOException {
        serverQueue.add(()-> {
            try {
                server.rejoinGame(nickname);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void startGame() throws IOException {
        serverQueue.add(()-> {
            try {
                server.startGame();
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.pickSecretComponent(myColor);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException {
        serverQueue.add(()-> {
            try {
                server.weldComponent(myColor, x, y, orientation);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.componentToSideboard(myColor);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws IOException {
        serverQueue.add(()-> {
            try {
                server.componentFromSideboard(myColor, index);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void discartComponent(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.discartComponent(myColor);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void scryDeck(PlayerColor color, int index) throws IOException {
        serverQueue.add(()-> {
            try {
                server.scryDeck(myColor, index);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void stopScrying(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.stopScrying(myColor);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    @Override
    public void placeRocket(PlayerColor color, int position) throws IOException {
        serverQueue.add(()-> {
            try {
                server.placeRocket(myColor, position);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        });
    }

    // here client methods (from VirtualClient interface)
    @Override
    public void reportError(String error) throws RemoteException {
        //TODO: chiamata metodo della View (la GUI mostrerà l'errore in maniera figa->forse ha senso passare da remoto l'errore e non solo la stringa per usare polimorfismo nel mostrarsi? )
        System.out.println("Error: " + error);
    }

    @Override //restituisce solo il gameType, così ogni giocatore che lo riceve si crea la partita in locale
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RemoteException {
        updaterQueue.add(()-> {
            modelUpdater.reportGameCreationSuccessfull(gameType,host,hostColor);
            view.setGame(modelUpdater.getGame());
            view.display();
            }
        );
        if(this.nickname.equals(host)){
            myColor=hostColor;
        }
    }

    @Override //il parametro diventa una mappa nick-colore; la routine di stampa può così mostrare il tipo di partita e i giocatori all'interno
    public void reportJoinedLobby(String nickname, PlayerColor color) throws RemoteException {
        updaterQueue.add(()-> {
            modelUpdater.reportJoinedLobby(nickname, color);
            view.display();
        });
        if(this.nickname.equals(nickname)){
            myColor=color;
        }
        //
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RemoteException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    //ASSEMBLING
    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws RemoteException {
        updaterQueue.add(()->modelUpdater.reportPickedComponent(component_id, orientation));

    }

    @Override
    public void updateState(State newState) throws RemoteException {
        updaterQueue.add(()->modelUpdater.updateState(newState));
        //TODO update state per la view (da capire se integrare nella routine di stampa)
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws RemoteException{
        updaterQueue.add(()->modelUpdater.updateComponent(color, componentID, x, y, orientation));
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RemoteException{
        updaterQueue.add(()->modelUpdater.reportInsertionToSideboard(index));
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws RemoteException{
        updaterQueue.add(()->modelUpdater.reportPickedFromSideboard(component_id,index));
    }

    @Override
    public void reportDiscart(int component_id, PlayerColor color) throws RemoteException {
        updaterQueue.add(()->modelUpdater.reportDiscart(component_id,color));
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
        updaterQueue.add(()->modelUpdater.reportPlayerPlacedRocket(color, position));
    }
}
