package it.polimi.ingsw.app.networking.rmi.server;

import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.model.player.Ship;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Optional;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi{
    final HashMap<String,VirtualClientRmi> clients = new HashMap<>();
    final HashMap<PlayerColor,String> colorToNick = new HashMap<>();
    final Controller controller;

    public RmiServer() throws RemoteException {
        super();
        this.controller = new Controller();
    }

    public static void main(String[] args) throws RemoteException {
        final String serverName = "AdderServer";

        VirtualServerRmi server = new RmiServer();

        Registry registry = LocateRegistry.createRegistry((Integer.parseInt(args[1])));

        registry.rebind(serverName, server);

        System.out.println("RMI Server bound");
    }

    @Override
    public void connect(VirtualClientRmi client, String nickname) throws RemoteException,Exception{
        synchronized (this.clients) {
            if(this.clients.containsKey(nickname)){
                throw new Exception("This username is already taken :(");
            }
            else {
                setNickName(nickname,client);
                setNickName(nickname);
            }
            //TODO routine che comunica lo stato della lobby al nuovo giocatore
        }
    }

    @Override //under the carpet
    public void setNickName(String nickname) throws RemoteException, IllegalNicknameExc {
        System.out.println("Client " + nickname + " connected");
    }
    public void setNickName(String nickname,VirtualClientRmi client) throws RemoteException, IllegalNicknameExc {
        this.clients.put(nickname, client);
    }

    // here server methods (from VirtualServerRmi interface)
    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws IllegalArgumentException, GameAlreadyStartedExc {
       try {
           controller.createGame(gameType);
           controller.getGame().addPlayer(nickname, color);
           colorToNick.put(color,nickname);
           // some method to show the creation of the new game.
           System.out.println("Game successfully created by "+nickname);
           //update success
            for(VirtualClientRmi client : clients.values()){
                client.reportGameCreationSuccessfull(gameType,nickname,color);
            }

       } 
       catch (Exception e) {
               try {
                   clients.get(nickname).reportError(e.getMessage());
               }
               catch (RemoteException i) {
                   //TODO: idk, if unreachable maybe disconnect so remove player?
               }
       } 
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws NoMoreSpaceExc, InvalidStateExc {
        try {
            controller.getGame().addPlayer(nickname, color);
            colorToNick.put(color,nickname);
            // some method to show the creation of the new game.
            System.out.println(nickname+" joined the game");
            //update success
            for(VirtualClientRmi client : clients.values()){
                client.reportJoinedLobby(nickname,color);
            }

        }
        catch (Exception e) {
            try {
                throw e;
            }
            catch (RemoteException i) {
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }

    @Override
    public void rejoinGame(String nickname) throws IllegalArgumentException{ //TODO we will need to handle graceful disconnection!
        try{
            controller.getGame().restoreActivePlayer(nickname);
            //TODO if we removed from clients and colorToNick we should add back
            System.out.println("Player "+nickname+"successfully rejoined the game");
            for (VirtualClientRmi client : clients.values()){
                client.reportRejoinedLobby(nickname);
            }
        } catch (Exception e) {
            try {
                throw e;
            }
            catch (RemoteException i) {
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }

    @Override
    public void pickSecretComponent(PlayerColor color) throws HandFullExc, AlreadyFinishedExc {
        try{
            controller.getGame().pickSecretComponent(color);
            System.out.println(color + " player picked a component");
            Component picked = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            clients.get(colorToNick.get(color)).reportPickedComponent(picked.getComponentID(), picked.getOrientation());
        }catch (Exception e) {
            try {
                throw e;
            } catch (RemoteException i) {
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }

    @Override
    public void startGame() throws RemoteException, InvalidStateExc {
        if(controller.getGame().getCurr_state()!= State.SET_UP){
            throw  new InvalidStateExc();
        }
        if(State.SET_UP.canAdvance(controller.getGame())){
            State.SET_UP.advanceAndStart(controller.getGame());
        }
        System.out.println("Game started: assembling state");
        for(VirtualClientRmi client : clients.values()){
            client.updateState(controller.getGame().getCurr_state());
        }
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws RemoteException,InvalidSpaceExc, HandEmptyExc, WrongItemExc{
        try{
            Component welding = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            controller.getGame().weldComponent(color, x, y,orientation);
            System.out.println("Player "+ color + " placed Component "+ welding.getComponentID() + " in position "+x+", "+y);
            for(VirtualClientRmi client : clients.values()){
                client.updateComponent(color,welding.getComponentID(), x, y , orientation);
            }
        } catch (Exception e) {
            try{
                throw e;
            }
            catch(RemoteException i){
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws RemoteException,HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc{
        try{
            Component component = controller.getGame().getPlayerFromColor(color).getCurrentPick();
            controller.getGame().componentToSideBoard(color);
            System.out.println(color+"player stored a component to Sideboard");
            Ship ship = controller.getGame().getPlayerFromColor(color).getShip();
            clients.get(colorToNick.get(color)).reportInsertionToSideboard(ship.getSideboard().indexOf(Optional.of(component))); //TODO not sure it works with Optional
        } catch(Exception e) {
            try{
                throw e;
            }
            catch(RemoteException i){
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws RemoteException, EmptyExc, HandFullExc, AlreadyFinishedExc {
        try {
            controller.getGame().componentFromSideBoard(color, index);
            System.out.println(color+"player took component from Sideboard position "+(index+1));
            int component_id = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
            clients.get(colorToNick.get(color)).reportPickedFromSideboard(component_id, index);
        } 
        catch (Exception e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            } 
            catch (RemoteException i) {
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
    @Override
    public void discartComponent(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc {
        try {
            int component_id = controller.getGame().getPlayerFromColor(color).getCurrentPick().getComponentID();
            controller.getGame().discardComponent(color);
            System.out.println(color+" player discarted "+component_id+" from hand");
            clients.get(colorToNick.get(color)).reportDiscart(component_id, color);
        } 
        catch (Exception e) {
            try {
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            } 
            catch (RemoteException i) {
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
    @Override
    public void scryDeck(PlayerColor color, int index) throws RemoteException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
        try{
            controller.getGame().scryPrepDeck(color, index);
            System.out.println("Player "+ color + " took deck in position"+ (index+1));
            for(VirtualClientRmi client : clients.values()){
                client.reportDeckTaken(color, index); 
            }
        } catch (Exception e) {
            try{
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }
            catch(RemoteException i){
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
    @Override
    public void stopScrying(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc {
        try{
            int deck_index = controller.getGame().getPlayerFromColor(color).getDeckIndex();
            controller.getGame().stopScrying(color);
            System.out.println("Player "+ color + " returned deck in position"+ (deck_index+1));
            for(VirtualClientRmi client : clients.values()){
                client.reportDeckAvailable(color, deck_index);
            }
        } catch (Exception e) {
            try{
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }
            catch(RemoteException i){
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
    @Override
    public void placeRocket(PlayerColor color, int position) throws RemoteException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc {
        try{
            controller.getGame().placeRocket(color, position);
            System.out.println("Player "+ color + " placed his rocket in "+ position+" position");
            for(VirtualClientRmi client : clients.values()){
                client.reportPlayerPlacedRocket(color, position);
            }
        } catch (Exception e) {
            try{
                clients.get(colorToNick.get(color)).reportError(e.getMessage());
            }
            catch(RemoteException i){
                System.err.println(i.getMessage());
                //TODO: idk, if unreachable maybe disconnect so remove player?
            }
        }
    }
}
