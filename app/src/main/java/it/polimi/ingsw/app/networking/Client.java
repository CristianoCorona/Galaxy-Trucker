package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public abstract class Client implements VirtualClient, VirtualServer {
    protected String nickname;
    protected PlayerColor myColor;
    protected ModelUpdater modelUpdater = new ModelUpdater();
    static protected View view; //GUI/TUI (settata a costruttore chiamato nella classe Start leggendo da terminale) TODO
    protected Thread updaterThread;
    protected Thread viewThread;
    static protected BlockingQueue<Runnable> viewQueue = new LinkedBlockingQueue<>();
    protected BlockingQueue<Runnable> updaterQueue = new LinkedBlockingQueue<>();
    protected final BlockingQueue<Runnable> serverQueue = new LinkedBlockingQueue<>();
    protected Thread serverThread;
    protected VirtualServer server;
    private boolean taskCompleted = false;
    Thread inputThread;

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

        viewThread = new Thread(()-> {
            while(true) {
                try {
                    viewQueue.take().run();
                } catch (InterruptedException e) {
                    viewThread.interrupt();
                }
            }
        });
        viewThread.start();

        inputThread = new  Thread(()-> {
            Scanner scanner = new Scanner(System.in);
            while(!Thread.interrupted()){
                String command = scanner.nextLine();
                if(command.isBlank()){ //
                    Client.viewQueue.add(()->{
                        Client.view.display();
                    });
                }
                else
                    Client.viewQueue.add(()->{
                        Client.view.handleInput(command);
                    });
            }
        });
    }

    public void enqueueView(Runnable r){
        viewQueue.add(r);
    }

    public PlayerColor getMyColor() { return myColor;}

    public static View getView(){
        return view;
    }

    public static void setView(View toSet){ view = toSet;}

    public void displayException(Exception e){
        view.handleException(e);
    }

    @Override
    public void connect(VirtualClient client, String nickname) throws IOException,IllegalArgumentException{
        try {
            this.server.connect(this, nickname);
            this.nickname = nickname;
        }
        catch(Exception e) {
        }
    }

    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.createGame(gameType, nickname, color);
                myColor = color;
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.joinGame(nickname, color);
                myColor = color;
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);;
            }
        });
    }

    @Override
    public void startGame() throws IOException {
        serverQueue.add(()-> {
            try {
                server.startGame();
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.pickSecretComponent(myColor);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void pickSeenComponent(PlayerColor color, int idx) throws IOException {
        serverQueue.add(()-> {
            try {
                server.pickSeenComponent(myColor,idx);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    public void rotatePickedRight(){
        updaterQueue.add(()->{
            LightComponent curr = modelUpdater.getGame().getPlayerFromColor(myColor).getCurrentPick();
            if (curr == null){
                view.handleException(new Exception("You don't have a current pick!"));
                return;
            }
            Orientation[] directions = Orientation.values();
            curr.setOrientation(directions[(curr.getOrientation().ordinal() + 3) % directions.length]);
            view.handleDisplay();
        });
    }

    public void rotatePickedLeft(){
        updaterQueue.add(()->{
            LightComponent curr = modelUpdater.getGame().getPlayerFromColor(myColor).getCurrentPick();
            if (curr == null){
                view.handleException(new Exception("You don't have a current pick!"));
                return;
            }
            Orientation[] directions = Orientation.values();
            curr.setOrientation(directions[(curr.getOrientation().ordinal() + 1) % directions.length]);
            view.handleDisplay();
        });
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException {
        serverQueue.add(()-> {
            try {
                server.weldComponent(myColor, x, y, orientation);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (RuntimeException e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.componentToSideboard(myColor);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws IOException {
        serverQueue.add(()-> {
            try {
                server.componentFromSideboard(myColor, index);
            }
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void discartComponent(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.discartComponent(myColor);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void flipHourglass(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.flipHourglass(myColor);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void scryDeck(PlayerColor color, int index) throws IOException {
        serverQueue.add(()-> {
            try {
                server.scryDeck(myColor, index);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void stopScrying(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try {
                server.stopScrying(myColor);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void placeRocket(PlayerColor color, int position) throws IOException {
        serverQueue.add(()-> {
            try {
                server.placeRocket(myColor, position);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void destroyComponent(PlayerColor color, int x, int y) throws IOException {
        serverQueue.add(()-> {
            try {
                server.destroyComponent(color, x, y);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void addCrewmates(PlayerColor color, int row, int col, int type) throws IOException {
        serverQueue.add(()-> {
            try{
                server.addCrewmates(color, row, col, type);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void drawCard(PlayerColor color) throws IOException {
        serverQueue.add(()-> {
            try{
                server.drawCard(color);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void effect(PlayerColor color) throws IOException {
        serverQueue.add(() -> {
            try{
                server.effect(color);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);            }
        });
    }

    @Override
    public void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws IOException {
        serverQueue.add(() -> {
            try{
                server.improveCriterion(color, row_bat, col_bat, row_comp, col_comp);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);
            }
        });
    }

    @Override
    public void handleCrewChoice(PlayerColor color, int row, int col, int num) throws IOException {
        serverQueue.add(() -> {
            try{
                server.handleCrewChoice(color,row,col,num);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);             }
        });
    }

    @Override
    public void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws IOException {
        serverQueue.add(() -> {
            try{
                server.useBatteryForHit(color,choice,row,col);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);             }
        });
    }

    @Override
    public void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws IOException {
        serverQueue.add(() -> {
            try{
                server.handleGoodsChoiceTake(color, index, row, col);;
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);             }
        });
    }

    @Override
    public void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws IOException {
        serverQueue.add(() -> {
            try{
                server.handleGoodsChoiceLeave(color, row, col, index);
            } 
            catch (IOException i) {
                view.handleException(new Exception("Connextion lost, server whent bye bye. Sayonara in 5 seconds"));
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            catch (Exception e) {
                view.handleException(e);             }
        });
    }

    @Override
    public void handlePlanetChoice(PlayerColor color, int idx) throws IOException {
        serverQueue.add(() -> {
            try{
                server.handlePlanetChoice(color, idx);
            } catch (Exception e) {
                view.handleException(e);             }
        });
    }

    @Override
    public void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws IOException {
        serverQueue.add(() -> {
            try{
                server.handleChoice(color, choice,row_bat, col_bat, row_comp, col_comp, num);
            } catch (Exception e) {
                view.handleException(e);             }
        });
    }

    //TODO split: here client methods (from VirtualClient interface)
    @Override
    public void reportError(String error) throws RemoteException {
        view.handleException(new Exception(error));    }

    @Override //restituisce solo il gameType, così ogni giocatore che lo riceve si crea la partita in locale
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RemoteException {
        updaterQueue.add(()-> {
            modelUpdater.reportGameCreationSuccessfull(gameType,host,hostColor);
            view.setModelUpdater(modelUpdater);
            if(this.nickname.equals(host)){
                myColor=hostColor;
                modelUpdater.setMyPlayer(hostColor);
                view.display();
            }
        });
    }

    @Override //il parametro diventa una mappa nick-colore; la routine di stampa può così mostrare il tipo di partita e i giocatori all'interno
    public void reportJoinedLobby(Map<String,PlayerColor> players) throws RemoteException {
        updaterQueue.add(()-> {
            modelUpdater.reportJoinedLobby(players);
            if(players.containsKey(this.nickname)){
                myColor=players.get(this.nickname);
                modelUpdater.setMyPlayer(players.get(this.nickname));
            }
            view.display();
        });
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RemoteException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    @Override
    public void updateState(State newState) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateState(newState);
            view = view.advance();
            if(newState.equals(State.ASSEMBLING)) {
                if(!modelUpdater.getGame().isFirstFlight()) {
                    modelUpdater.getGame().getHourGlass().start();
                }
                inputThread.start();
            }
            synchronized (this) {
                taskCompleted = true;
                this.notifyAll();
            }
        });
        //Sincronizzazione; voglio la view venga avviata nel main thread
        synchronized (this) {
            while(!taskCompleted){
                try {
                    this.wait();
                } catch (InterruptedException e) {
                    System.out.println("Interrupted");
                    Thread.currentThread().interrupt(); //Se il thread viene interrotto, l'attesa termina silenziosamente.
                    return;
                }
            }
            taskCompleted = false;
            viewQueue.add(()->view.start_view());
        }
    }

    @Override
    public void initScryDecks(List<List<String>> scryDecks) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.initScryDecks(scryDecks);
        });
    }

    //ASSEMBLING
    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportPickedComponent(component_id, orientation);
            view.handleDisplay();
        });
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws RemoteException{
        updaterQueue.add(()->{
            modelUpdater.updateComponent(color, componentID, x, y, orientation);
            if(color.equals(myColor))
                view.handleDisplay(); //Visualizzo l'update solo se è una mia pick
        });
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RemoteException{
        updaterQueue.add(()->{
            modelUpdater.reportInsertionToSideboard(index);
            view.handleDisplay();
        });
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws RemoteException{
        updaterQueue.add(()->{
            modelUpdater.reportPickedFromSideboard(component_id,index);
            view.handleDisplay();
        });
    }

    @Override
    public void reportDiscart(int component_id, PlayerColor color) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportDiscart(component_id,color);
            if(color.equals(myColor))
                view.handleDisplay(); //Osservo che lo scarto è andato a buon fine solo se sono io l'autore; altrimenti aggiorno solo il modello e lo vedrò alla mia prossima azione!
        });
    }

    @Override
    public void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws RemoteException{
        updaterQueue.add(()->{
            modelUpdater.reportHourglassFlipped(color, remainingFlips);
            view.handleDisplay();
        });
    }

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportDeckTaken(color,index);
            if(color.equals(myColor)){
                view.handleDisplay();
            }
        });
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportDeckAvailable(color,index);
            if(color.equals(myColor)){
                view.handleDisplay();
            }
        });

    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportPlayerPlacedRocket(color, position);
            if(color.equals(myColor))
                viewQueue.add(()->view.waitState());
        });
    }

    @Override
    public void reportValidShips(Map<PlayerColor, Boolean> valid) throws RemoteException{
        updaterQueue.add(()->{
            modelUpdater.reportValidShips(valid);
        });
    }

    @Override
    public void fillWithHumans() throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.fillWithHumans();
        });
    }

    @Override
    public void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updatePrimaryInfo(color,row,col,type);
        });
    }

    @Override
    public void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateUnitRemoved(color,row,col,num);
        });
    }

    @Override
    public void updateContext(DTOContext context) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateContext(context);
        });
    }

    public void setModelUpdater(ModelUpdater model) {
        modelUpdater = model;       //per risolvere un problema nella gui
    }

    @Override
    public void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportBasicCriterion(criterionResult);
        });
    }

    @Override
    public void reportImprovedCriterion(PlayerColor color, int result) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportImprovedCriterion(color,result);
        });
    }

    @Override
    public void updateRocketPositions(Map<PlayerColor, Integer[]> rocketPositions) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateRocketPositions(rocketPositions);
        });
    }

    @Override
    public void updateCredits(Map<PlayerColor, Integer> credits) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateCredits(credits);
        });
    }

    @Override
    public void updatePlayers(List<PlayerColor> players) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updatePlayers(players);
        });
    }

    @Override
    public void updateHitComponents(Map<PlayerColor, Integer[]> hitComponents) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.updateHitComponents(hitComponents);
        });
    }

    @Override
    public void reportShipSafe(Map<PlayerColor, Boolean> shipSafes) throws RemoteException {
        updaterQueue.add(()->{
            modelUpdater.reportShipSafe(shipSafes);
        });
    }
}
