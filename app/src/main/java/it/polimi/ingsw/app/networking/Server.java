package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.ContextType;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.model.player.Ship;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public abstract class Server implements VirtualServer{
    static protected final Controller controller = new Controller();
    static protected final HashMap<String,VirtualClient> clients = new HashMap<>();
    static protected PlayerColor hostColor;
    static protected final HashMap<PlayerColor,String> colorToNick = new HashMap<>();
    static protected EffectUpdater effectUpdater;

    @Override
    public void connect(VirtualClient client, String nickname) throws IOException, IllegalNicknameExc {
        synchronized (clients) {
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
    public void createGame(String gameType, String nickname, PlayerColor color) throws IOException, IllegalArgumentException, GameAlreadyStartedExc {
        try {
            synchronized (controller) {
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
            throw e;
        }
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws NoMoreSpaceExc, InvalidStateExc, IOException {
        try {
            synchronized (controller) {
                controller.getGame().addPlayer(nickname, color);
                colorToNick.put(color, nickname);
            }
            // some method to show the creation of the new game.
            System.out.println(nickname+" joined the game");
            //update success
            //create game for the player who just joined
            clients.get(nickname).reportGameCreationSuccessfull(controller.getGameType(),colorToNick.get(hostColor),hostColor);
            Map<String,PlayerColor> players = new HashMap<>();
            for(PlayerColor c : colorToNick.keySet()){ //reverse the map; clients might have only their nicks
                players.put(colorToNick.get(c),c);
            }
            for(VirtualClient client : clients.values()){
                try {
                    client.reportJoinedLobby(players);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        catch (RuntimeException e) {
            throw e;
        }
    }

    @Override
    public void rejoinGame(String nickname) throws IOException,IllegalArgumentException{ //TODO we will need to handle graceful disconnection!
        try{
            synchronized (controller) {
                controller.getGame().restoreActivePlayer(nickname);
                //TODO if we removed from clients and colorToNick we should add back
            }
            System.out.println("Player "+nickname+"successfully rejoined the game");
            for (VirtualClient client : clients.values()){
                try {
                    client.reportRejoinedLobby(nickname);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (RuntimeException e) {
            throw e;
        }
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws IOException, HandFullExc, AlreadyFinishedExc {
        Component picked;
        try{
            synchronized (controller) {
                controller.getGame().pickSecretComponent(color);
                System.out.println(color + " player picked a component");
                picked = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            }
            try {
                clients.get(colorToNick.get(color)).reportPickedComponent(picked.getComponentID(), picked.getOrientation());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }catch (RuntimeException e) {
            throw e;
        }
    }

    @Override
    public void pickSeenComponent(PlayerColor color, int idx) throws IOException, HandFullExc, AlreadyFinishedExc {
        Component picked;
        try{
            synchronized (controller) {
                controller.getGame().pickSeenComponent(color, idx);
                System.out.println(color + " player picked seen component " + idx);
                picked = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            }
            try{
                clients.get(colorToNick.get(color)).reportPickedComponent(picked.getComponentID(), picked.getOrientation());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            throw e;
        }
    }

    @Override
    public void startGame() throws IOException, InvalidStateExc {
        synchronized (controller) {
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
                for (VirtualClient client : clients.values()) {
                    try {
                        client.updateState(controller.getGame().getCurr_state()); //TODO si potrebbe creare un thread per Client su cui chiamare in maniera asincrona i metodi di update!
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                throw e;
            }
        }
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException,InvalidSpaceExc, HandEmptyExc, WrongItemExc{
        Component welding;
        try{
            synchronized (controller) {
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
            throw e;
        }
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws IOException,HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc{
        try{
            synchronized (controller) {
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
            throw e;

        }
    }
    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws IOException, EmptyExc, HandFullExc, AlreadyFinishedExc {
        int component_id;
        try {
            synchronized (controller) {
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
            throw e;
        }
    }
    @Override
    public void discartComponent(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        int component_id;
        try {
            synchronized (controller) {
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
            throw e;
        }
    }
    @Override
    public void scryDeck(PlayerColor color, int index) throws IOException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
        try{
            synchronized (controller) {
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
            throw e;
        }
    }
    @Override
    public void stopScrying(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        int deck_index;
        try{
            synchronized (controller) {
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
            throw e;
        }
    }
    @Override
    public void placeRocket(PlayerColor color, int position) throws IOException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc {
        synchronized (controller) {
            try {
                controller.getGame().placeRocket(color, position);
                System.out.println("Player " + color + " placed his rocket in " + position + " position");
                //TODO se si avanza di stato (ultimo player piazza il razzo) bisogna notificarlo a tutti e andare in verification

                for (VirtualClient client : clients.values()) {
                    client.reportPlayerPlacedRocket(color, position);
                    try {
                        State curr = controller.getGame().getCurr_state();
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
                                //TODO
                            }
                            case FLIGHT -> { //tutte le navi vanno && FirstFlight (non c'è scelta sull'equipaggio)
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
                throw e;
            }
        }
    }

    @Override
    public void destroyComponent(PlayerColor color, int x, int y) throws IOException {
        synchronized (controller) {
            try{
                controller.getGame().destroyComponent(color,x,y);
                System.out.println("Player "+ color + " destroyed component in position "+ x +"," + y);
                for(VirtualClient client : clients.values()){
                    try{
                        client.updateComponent(color,-1,x,y,null); //-1 rappresenterà il valore default per indicare il pezzo "nullo", cioè la distruzione
                        if(controller.getGame().getPlayerFromColor(color).isValidShip()){
                            Map<PlayerColor,Boolean> valid  = new HashMap<>();
                            valid.put(color,true);
                            client.reportValidShips(valid); //Player's ship is now valid
                        }
                        State currState = controller.getGame().getCurr_state();
                        if (currState.equals(State.PREPARING_FLIGHT)){ //Intermediate
                            //TODO aggiorna stato
                            client.updateState(currState);
                        } else if (currState.equals(State.FLIGHT)){ //FirstFlight
                            //TODO aggiorna stato
                            effectUpdater = new EffectUpdater(clients.values().stream().toList(), controller.getGame());
                            client.updateState(currState);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                throw e;
            }
        }
    }

    @Override
    public void drawCard(PlayerColor color) throws IOException,InvalidStateExc {
        synchronized (controller) {
            try {
                controller.getGame().drawCard(color);
                for (VirtualClient client : clients.values()) {
                    try {
                        Context context = controller.getGame().getContext();
                        DTOContext dto = new DTOContext(context);
                        client.updateContext(dto);
                        client.updateState(State.RESOLVING_CARD);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) { //TODO pensa alla transizione a ENDGAME
                throw e;
            }
        }
    }

    @Override
    public void effect(PlayerColor color) throws IOException, InvalidStateExc, IllegalArgumentException {
        synchronized (controller) {
            try {
                controller.getGame().effect(color);
                for (VirtualClient client : clients.values()) {
                    try {
                        //Context update
                        Context context = controller.getGame().getContext();
                        DTOContext dto = new DTOContext(context);
                        client.updateContext(dto);
                        //Updates due to card's effect
                        effectUpdater.updateEffect();
                        client.updateState(controller.getGame().getCurr_state()); //TODO potresti finire in Flight/Validation/Endgame(?)
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (RuntimeException e) {
                throw e;
            }
        }
    }

    @Override
    public void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws IOException,NoMoreToRemoveExc, InvalidStateExc {
        synchronized (controller) {
            try {
                Player target = controller.getGame().getPlayerFromColor(color);
                controller.getGame().improveCriterion(color, row_bat, col_bat, row_comp, col_comp);
                for (VirtualClient client : clients.values()) {
                    try{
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
                throw e;
            }
        }
    }

    @Override
    public void handleCrewChoice(PlayerColor color, int row, int col, int num) throws RemoteException {
        synchronized (controller){
            try {
                controller.getGame().handleChoice(color,true,0,0,row,col,num);
                for(VirtualClient client : clients.values()){
                    try {
                        client.updateUnitRemoved(color,row,col,num);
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
                throw e;
            }
        }
    }
}
