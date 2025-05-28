package it.polimi.ingsw.app.client;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightFirstFlight;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.game.LightIntermediateFlight;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.rmi.RemoteException;

public class ModelUpdater implements VirtualClient {
    LightGame game;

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
    }

    @Override
    public void reportJoinedLobby(String nickname, PlayerColor color) throws RuntimeException {
        game.addPlayer(nickname,color);
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RuntimeException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    public void reportPickedComponent(int component_id, Orientation orientation, PlayerColor color) throws RuntimeException {
        LightComponent component = null; //TODO ricostuzione component dal JSON (inserire JSON nel Jar)
        //rotazione
        game.getPlayerFromColor(color).setCurrentPick(component);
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







}
