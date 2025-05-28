package it.polimi.ingsw.app.client;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightFirstFlight;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.game.LightIntermediateFlight;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.RemoteException;

public class ModelUpdater implements VirtualClient {
    LightGame game;
    LightPlayer myPlayer;

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RuntimeException {
        switch (gameType) {
            case "FirstFlight":
                game = new LightFirstFlight();
                break;
            case "IntermediateFlight":
                game = new LightIntermediateFlight();
                break;
            default:
                throw new IllegalArgumentException("Invalid game_type");
        }
        game.addPlayer(host,hostColor);
        myPlayer = game.getPlayerFromColor(hostColor);
    }

    @Override
    public void reportJoinedLobby(String nickname, PlayerColor color) throws RuntimeException {
        game.addPlayer(nickname,color);
        myPlayer = game.getPlayerFromColor(color);
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RuntimeException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws RuntimeException {
        LightComponent component = null; //TODO ricostuzione component dal JSON (inserire JSON nel Jar)
        //rotazione
        myPlayer.setCurrentPick(component);
    }

    @Override
    public void updateState(State newState) throws RuntimeException {
        game.setState(newState);
    }

    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws RuntimeException{
        LightComponent component = null; //TODO ricostuzione component dal JSON (inserire JSON nel Jar)
        //rotazione
        game.getPlayerFromColor(color).getShip().setComponent(x,y,component);
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RuntimeException{
        LightComponent toSideboard = myPlayer.getCurrentPick();
        myPlayer.toSideBoard(toSideboard,index);
        myPlayer.setCurrentPick(null);
    }

    @Override
    public void reportPickedFromSideboard(String component_code, int index) throws RuntimeException{
        myPlayer.setCurrentPick(myPlayer.getShip().getSideboard().get(index).get());
    }

    @Override
    public void reportDiscart(String component_code) throws RuntimeException {
        game.addSeenComponent(myPlayer.getCurrentPick());
        myPlayer.setCurrentPick(null);
    }

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws RuntimeException{
        //TODO with cards
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws RuntimeException{
        //TODO with cards
    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws RuntimeException{
        LightPlayer finished = game.getPlayerFromColor(color);
        game.getFlightboard().setRocket(finished.getRocket(),position);
    }

    @Override
    public void reportError(String error) throws RuntimeException{
    }
}
