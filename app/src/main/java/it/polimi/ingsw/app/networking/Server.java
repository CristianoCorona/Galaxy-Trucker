package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.model.player.Ship;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

public abstract class Server implements VirtualServer {
    static protected final Controller controller = new Controller();
    static protected final HashMap<String,VirtualClient> clients = new HashMap<>();
    static protected PlayerColor hostColor;
    static protected final HashMap<PlayerColor,String> colorToNick = new HashMap<>();
    static protected EffectUpdater effectUpdater;
    protected Thread timerThread;

    @Override
    public void connect(VirtualClient client, String nickname) throws RemoteException, IllegalNicknameExc {
        synchronized (controller){
            if(clients.containsKey(nickname)){
                throw new IllegalNicknameExc();
            }
            else {
                System.out.println("Client " + nickname + " connected");

                clients.put(nickname, client);

            }
        }
    }

    // here server methods (from VirtualServerRmi interface)
    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws RemoteException, IllegalArgumentException, GameAlreadyStartedExc {
        try {
            synchronized (controller){
                controller.createGame(gameType);
                controller.getGame().addPlayer(nickname, color);
                colorToNick.put(color, nickname);
                this.hostColor = color;
            }
            // some method to show the creation of the new game.
            System.out.println("Game successfully created by "+nickname);
            //update success
            for(VirtualClient client : clients.values()){
                try {
                    client.reportGameCreationSuccessfull(gameType, nickname, color);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        catch (RuntimeException e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws NoMoreSpaceExc, InvalidStateExc, RemoteException {
        try {
            synchronized (controller){
                controller.getGame().addPlayer(nickname, color);
                colorToNick.put(color, nickname);
            }
            // some method to show the creation of the new game.
            System.out.println(nickname+" joined the game");
            //update success
            //create game for the player who just joined
            try {
                clients.get(nickname).reportGameCreationSuccessfull(controller.getGameType(), colorToNick.get(hostColor), hostColor);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            Map<String,PlayerColor> players = new HashMap<>();
            for(PlayerColor c : colorToNick.keySet()){ //reverse the map; clients might have only their nicks
                players.put(colorToNick.get(c),c);
            }
            for(String nick : colorToNick.values()){
                try {
                    clients.get(nick).reportJoinedLobby(players);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        catch (RuntimeException e) {
            try {
                clients.get(nickname).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws RemoteException, HandFullExc, AlreadyFinishedExc {
        Component picked;
        try{
            synchronized (controller.getGame()) {
                controller.getGame().pickSecretComponent(color);
                picked = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            }
            try {
                System.out.println(color + " player picked a component");
                clients.get(colorToNick.get(color)).reportPickedComponent(picked.getComponentID(), picked.getOrientation());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }

    @Override
    public void pickSeenComponent(PlayerColor color, int idx) throws RemoteException, HandFullExc, AlreadyFinishedExc {
        Component picked;
        try{
            synchronized (controller.getGame()) {
                controller.getGame().pickSeenComponent(color, idx);
                picked = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            }
            try{
                System.out.println(color + " player picked seen component " + idx);
                clients.get(colorToNick.get(color)).reportPickedComponent(picked.getComponentID(), picked.getOrientation());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }

    @Override
    public void startGame() throws RemoteException, InvalidStateExc {
        synchronized (controller.getGame()) {
            try {
                if (controller.getGame().getCurr_state() != State.SET_UP) {
                    throw new InvalidStateExc();
                }
                if (!State.SET_UP.canAdvance(controller.getGame())) {
                    throw new InvalidStateExc("Not enough players!");
                }
                State.SET_UP.advanceAndStart(controller.getGame());
                System.out.println("Game started: assembling state");
                effectUpdater = new EffectUpdater(clients.values().stream().toList(), controller.getGame());
                if(controller.getGameType().equals("IntermediateFlight")) {
                    timerThread = new Thread(()->{
                        while (!controller.getGame().getHourglass().getTimerEnded()) {
                            try {
                                Thread.sleep(500);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }
                        synchronized (controller.getGame()) {
                            for (VirtualClient client : clients.values()) {
                                try {
                                    client.updateState(controller.getGame().getCurr_state());
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    });
                    timerThread.start();
                }
                for (VirtualClient client : clients.values()) {
                    try {
                        if(!controller.getGame().isFirstFlight()){
                            //scryDecks
                            List<List<String>> scryDecks = new ArrayList<>();
                            for(int i=0;i<3;i++){
                                List<String> deck = controller.getGame().getFlightboard().getScryDeck(i).stream().map(Card::getImage).toList();
                                scryDecks.add(deck);
                            }
                            client.initScryDecks(scryDecks);
                        }
                        client.updateState(controller.getGame().getCurr_state()); //TODO si potrebbe creare un thread per Client su cui chiamare in maniera asincrona i metodi di update!
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                for (VirtualClient client : clients.values()) {
                    try {
                        client.reportError(e.getMessage());
                    } catch (IOException exc) {
                        System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                        try {
                            Thread.sleep(5000);
                        } catch (InterruptedException t) {
                        }
                        System.exit(1);
                    }
                }
            }
        }
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws RemoteException,InvalidSpaceExc, HandEmptyExc, WrongItemExc{
        Component welding;
        try{
            synchronized (controller.getGame()) {
                welding = controller.getGame().getPlayerFromColor(color).getCurrentPick();
                controller.getGame().weldComponent(color, x, y, orientation);
                System.out.println("Player " + color + " placed Component " + welding.getComponentID() + " in position " + x + ", " + y);
            }
            for(VirtualClient client : clients.values()){
                try {
                    client.updateComponent(color, welding.getComponentID(), x, y, orientation);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws RemoteException,HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc{
        try{
            synchronized (controller.getGame()) {
                Component component = controller.getGame().getPlayerFromColor(color).getCurrentPick();
                controller.getGame().componentToSideBoard(color);
                System.out.println(color + "player stored a component to Sideboard");
                Ship ship = controller.getGame().getPlayerFromColor(color).getShip();
                try {
                    clients.get(colorToNick.get(color)).reportInsertionToSideboard(ship.getSideboard().indexOf(Optional.of(component))); //TODO not sure it works with Optional
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch(RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws RemoteException, EmptyExc, HandFullExc, AlreadyFinishedExc {
        int component_id;
        try {
            synchronized (controller.getGame()) {
                controller.getGame().componentFromSideBoard(color, index);
                System.out.println(color + "player took component from Sideboard position " + (index + 1));
                component_id = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
            }
            try {
                clients.get(colorToNick.get(color)).reportPickedFromSideboard(component_id, index);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void discartComponent(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc {
        int component_id;
        try {
            synchronized (controller.getGame()) {
                component_id = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
                controller.getGame().discardComponent(color);
            }
            System.out.println(color+" player discarted "+component_id+" from hand");
            for (VirtualClient client : clients.values()) {
                try {
                    client.reportDiscart(component_id, color);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void flipHourglass(PlayerColor color) throws RemoteException, CannotFlipHourglassExc{
        try {
            synchronized (controller.getGame()) {
                controller.getGame().flipHourGlass(color);
            }
            int remainingFlips = controller.getGame().getHourglass().getRemainingFlips();
            System.out.println(color+" player flipped the hourglass! Remaining flips: "+remainingFlips);
            for (VirtualClient client : clients.values()) {
                try {
                    client.reportHourglassFlipped(color, remainingFlips);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void scryDeck(PlayerColor color, int index) throws RemoteException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
        try{
            synchronized (controller.getGame()) {
                controller.getGame().scryPrepDeck(color, index);
                System.out.println("Player " + color + " took deck in position" + (index + 1));
            }
            for(VirtualClient client : clients.values()){
                try {
                    client.reportDeckTaken(color, index);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void stopScrying(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc {
        int deck_index;
        try{
            synchronized (controller.getGame()) {
                deck_index = controller.getGame().getPlayerFromColor(color).getDeckIndex();
                controller.getGame().stopScrying(color);
            }
            System.out.println("Player "+ color + " returned deck in position"+ (deck_index+1));
            for(VirtualClient client : clients.values()){
                try {
                    client.reportDeckAvailable(color, deck_index);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (RuntimeException e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
        }
    }
    @Override
    public void placeRocket(PlayerColor color, int position) throws RemoteException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().placeRocket(color, position);
                System.out.println("Player " + color + " placed his rocket in " + position + " position");
                //TODO se si avanza di stato (ultimo player piazza il razzo) bisogna notificarlo a tutti e andare in verification

                for (VirtualClient client : clients.values()) {
                    try {
                        State curr = controller.getGame().getCurr_state();
                        client.reportPlayerPlacedRocket(color, position);
                        switch (curr) {
                            case VALIDATION -> { //qualche nave non va
                                HashMap<PlayerColor, Boolean> valid = new HashMap<>();
                                for (PlayerColor col : colorToNick.keySet()) {
                                    valid.put(col, controller.getGame().getPlayerFromColor(col).isValidShip());
                                }
                                client.reportValidShips(valid);
                                client.updateState(curr);
                                break;
                            }
                            case PREPARING_FLIGHT -> { //tutte le navi vanno && IntermediateFlight
                                Map<PlayerColor,Boolean> ready = new HashMap<>();
                                for(PlayerColor col : colorToNick.keySet()) { //fill with humans
                                    client.updatePrimaryInfo(col,2,3, Type.HUMAN.ordinal());
                                    ready.put(col,controller.getGame().getPlayerFromColor(col).getShipReady());
                                }
                                client.reportValidShips(ready); //we use ValidShip as ReadyShip on client for thsi phase. At the end every one will have ValidShip back to true, as it should be
                                client.updateState(curr);
                            }
                            case FLIGHT -> { //tutte le navi vanno && FirstFlight (non c'è scelta sull'equipaggio)
                                client.fillWithHumans();
                                client.updateState(curr);
                            }
                            default -> { //still in ASSEMBLING
                                break;
                            }
                        }

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException t) {
                }
                System.exit(1);
            }
            }
        }
    }

    @Override
    public void destroyComponent(PlayerColor color, int x, int y) throws RemoteException {
        synchronized (controller.getGame()) {
            try{
                controller.getGame().destroyComponent(color,x,y);
                System.out.println("Player "+ color + " destroyed component in position "+ x +"," + y);
                for(VirtualClient client : clients.values()){
                    try{
                        client.updateComponent(color,-1,x,y,Orientation.NORTH); //-1 rappresenterà il valore default per indicare il pezzo "nullo", cioè la distruzione
                        if(controller.getGame().getPlayerFromColor(color).isValidShip()){
                            Map<PlayerColor,Boolean> valid  = new HashMap<>();
                            valid.put(color,true);
                            client.reportValidShips(valid); //Player's ship is now valid
                        }
                        State currState = controller.getGame().getCurr_state();
                        if (currState.equals(State.PREPARING_FLIGHT)){ //Intermediate
                            Map<PlayerColor,Boolean> ready = new HashMap<>();
                            for(PlayerColor col : colorToNick.keySet()) { //fill with humans
                                client.updatePrimaryInfo(col,2,3, Type.HUMAN.ordinal());
                                ready.put(col,controller.getGame().getPlayerFromColor(col).getShipReady());
                            }
                            client.reportValidShips(ready); //we use ValidShip as ReadyShip on client for this phase. At the end every one will have ValidShip back to true, as it should be
                            client.updateState(currState);
                        } else if (currState.equals(State.FLIGHT)){ //FirstFlight
                            client.fillWithHumans();
                            client.updateState(currState);
                        } else { //Resolving_card
                            DTOContext dto = new DTOContext(controller.getGame().getContext());
                            client.updateContext(dto);
                            //Updates due to card's effect
                            effectUpdater.updateEffect();
                            client.updateState(controller.getGame().getCurr_state());
                            client.updateState(currState);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                }catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }

    @Override
    public void addCrewmates(PlayerColor color, int row, int col, int type) throws RemoteException {
        synchronized (controller.getGame()) {
            try{
                controller.getGame().addCrewmate(color,row,col,type);
                Map<PlayerColor,Boolean> ready = new HashMap<>();
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println("Player "+ color + " filled cabin in position "+row+" "+col+" with "+type);
                        for (PlayerColor playCol : colorToNick.keySet()) { //fill with humans
                            ready.put(playCol, controller.getGame().getPlayerFromColor(playCol).getShipReady());
                        }
                        client.reportValidShips(ready);
                        client.updatePrimaryInfo(color,row,col, type);
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                }catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }

    @Override
    public void drawCard(PlayerColor color) throws RemoteException,InvalidStateExc {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().drawCard(color);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println("Player "+ color + " drew a "+controller.getGame().getContext().getCurrentCard().getImage());
                        Context context = controller.getGame().getContext();
                        DTOContext dto = new DTOContext(context);
                        client.updateContext(dto);
                        client.updateState(State.RESOLVING_CARD);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) { //TODO pensa alla transizione a ENDGAME
                try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
            }
            }
        }
    }

    @Override
    public void effect(PlayerColor color) throws RemoteException, InvalidStateExc, IllegalArgumentException {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().effect(color);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println("Step forward card");
                        //Context update
                        Context context = controller.getGame().getContext();
                        DTOContext dto = new DTOContext(context);
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state()); //TODO potresti finire in Flight/Validation/Endgame
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
            }
            }
        }
    }

    @Override
    public void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws RemoteException,NoMoreToRemoveExc, InvalidStateExc {
        synchronized (controller.getGame()) {
            try {
                Player target = controller.getGame().getPlayerFromColor(color);
                controller.getGame().improveCriterion(color, row_bat, col_bat, row_comp, col_comp);
                for (VirtualClient client : clients.values()) {
                    try{
                        System.out.println(color+" Player used a battery from "+row_bat+" "+col_bat+"from "+target.getShip().getFromGrid(row_comp, col_comp).get().getComponentCode()+" in position "+ row_comp+" "+col_comp);
                        client.reportImprovedCriterion(color,target.getValueFromCriterion(controller.getGame().getContext().getCurrentCriterion()));
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
            }
            }
        }
    }

    @Override
    public void handleCrewChoice(PlayerColor color, int row, int col, int num) throws RemoteException {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().handleChoice(color, true, 0, 0, row, col, num);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println(color+" Player removed "+num+" crewmates from cabin in "+row+" "+col);
                        client.updateUnitRemoved(color, row, col, num);
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }

    @Override
    public void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws RemoteException {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().handleChoice(color, choice, row, col, 0, 0, 0);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println(color+" Player removed battery from "+row+" "+col+" to protect from a hit");
                        Map<PlayerColor,Boolean> safe = new HashMap<>();
                        safe.put(color,controller.getGame().getPlayerFromColor(color).getShipSafe());
                        client.reportShipSafe(safe);
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }

    public void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws RemoteException {
        synchronized (controller.getGame()) {
            try {
                int goodTaken = controller.getGame().getContext().getCurrentReward().get(index).ordinal();
                controller.getGame().handleChoice(color, true, 0, 0, row, col, index);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println(color+" Player took a good in index "+index+" and inserted it in "+row+" "+col);
                        Player target = controller.getGame().getPlayerFromColor(color);
                        client.updatePrimaryInfo(color, row, col, goodTaken);
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }
    @Override
    public void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws RemoteException {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().handleChoice(color, false, 0, 0, row, col, index);
                for (VirtualClient client : clients.values()) {
                    try {
                        System.out.println(color+" Player left "+GoodsType.values()[index]+" from cargo in "+row+" "+col);
                        client.updateUnitRemoved(color, row, col, index);
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    System.out.println("Connextion lost, one client whent bye bye. Sayonara in 5 seconds");
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException t) {
                    }
                    System.exit(1);
                }
            }
        }
    }

    @Override
    public void handlePlanetChoice(PlayerColor color, int idx) throws RemoteException {
        synchronized (controller) {
            try {
                controller.getGame().handleChoice(color, true, 0, 0, 0, 0, idx);
                for (VirtualClient client : clients.values()) {
                    try {
                        DTOContext dto = new DTOContext(controller.getGame().getContext()); //updates Planets
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    //disconnection
                }
            }
        }
    }

    @Override
    public void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws RemoteException {
        synchronized (controller.getGame()) {
            try {
                controller.getGame().handleChoice(color, choice, row_bat,col_bat,row_comp,col_comp,num);
                for (VirtualClient client : clients.values()) {
                    try { //generic report of context + observer
                        System.out.println(color+" Player chose "+choice+"in a generic choice" + controller.getGame().getContext().getChoice());
                        DTOContext dto = new DTOContext(controller.getGame().getContext());
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                try {
                    clients.get(colorToNick.get(color)).reportError(e.getMessage());
                } catch (IOException exc) {
                    //disconnection
                }
            }
        }
    }
}
