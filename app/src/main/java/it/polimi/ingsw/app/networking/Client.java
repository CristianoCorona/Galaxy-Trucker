package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.RemoteException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public abstract class Client implements VirtualClient, VirtualServer {
    protected String nickname;
    protected PlayerColor myColor;
    protected ModelUpdater modelUpdater = new ModelUpdater();
    protected View view; //GUI/TUI (settata a costruttore chiamato nella classe Start leggendo da terminale) TODO
    protected Thread updaterThread;
    protected BlockingQueue<Runnable> updaterQueue = new LinkedBlockingQueue<>();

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
    }

    // here client methods (from VirtualClient interface)
    @Override
    public void reportError(String error) throws RemoteException {
        //TODO: chiamata metodo della View (la GUI mostrerà l'errore in maniera figa->forse ha senso passare da remoto l'errore e non solo la stringa per usare polimorfismo nel mostrarsi? )
        System.out.println("Error: " + error);
    }

    @Override //restituisce solo il gameType, così ogni giocatore che lo riceve si crea la partita in locale
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RemoteException {
        updaterQueue.add(()-> modelUpdater.reportGameCreationSuccessfull(gameType,host,hostColor));
        if(this.nickname.equals(host)){
            myColor=hostColor;
        }
    }

    @Override //il parametro diventa una mappa nick-colore; la routine di stampa può così mostrare il tipo di partita e i giocatori all'interno
    public void reportJoinedLobby(String nickname, PlayerColor color) throws RemoteException {
        modelUpdater.reportJoinedLobby(nickname, color);
        if(this.nickname.equals(nickname)){
            myColor=color;
        }
        view.display();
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
