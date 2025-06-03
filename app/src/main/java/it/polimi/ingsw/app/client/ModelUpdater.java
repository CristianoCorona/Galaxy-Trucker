package it.polimi.ingsw.app.client;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightFirstFlight;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.game.LightIntermediateFlight;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Cabin;
import it.polimi.ingsw.app.server.model.components.LifeSupportSystem;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.StructuralModule;
import it.polimi.ingsw.app.server.model.components.connectors.OnePipe;
import it.polimi.ingsw.app.server.model.components.connectors.SmoothSide;
import it.polimi.ingsw.app.server.model.components.connectors.TwoPipe;
import it.polimi.ingsw.app.server.model.components.connectors.UniversalPipe;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.io.InputStream;
import java.rmi.RemoteException;

public class ModelUpdater implements VirtualClient {
    LightGame game;
    LightPlayer myPlayer;
    InputStream componentsFile;
    InputStream cardsFile;

    public ModelUpdater() {
        try {
            componentsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json");
            cardsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Card.json");
            if (componentsFile == null) {
                throw new RuntimeException("File components.json non trovato nel classpath");

            } else if (cardsFile == null) {
                throw new RuntimeException("File card.json non trovato nel classpath");
            }
        } catch (RuntimeException e) {
            System.err.println("Error while configuring Json files");
        }
    }


    private LightComponent buildComponent(int componentID){
        ObjectMapper mapper = new ObjectMapper();
        /*
        mapper.registerSubtypes(
                StructuralModule.class,
                LifeSupportSystem.class,
                Cabin.class
        );
        mapper.registerSubtypes(
                OnePipe.class,
                TwoPipe.class,
                UniversalPipe.class,
                SmoothSide.class
        );*/ //TODO registrandoli nella classe forse si può omettere; in caso rivaluta anche nel game

        try {
            JsonNode root = mapper.readTree(componentsFile);
            JsonNode componentNode = root.get(String.valueOf(componentID));
            return mapper.treeToValue(componentNode, LightComponent.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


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
        LightComponent component = buildComponent(component_id);
        component.setOrientation(orientation);
        myPlayer.setCurrentPick(component);
    }

    @Override
    public void updateState(State newState) throws RuntimeException {
        game.setState(newState);
    }

    @Override
    public void updateComponent(PlayerColor color, int component_id, int x, int y, Orientation orientation) throws RuntimeException{
        LightComponent component = buildComponent(component_id);
        component.setOrientation(orientation);
        game.getPlayerFromColor(color).getShip().setComponent(x,y,component);
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RuntimeException{
        LightComponent toSideboard = myPlayer.getCurrentPick();
        myPlayer.toSideBoard(toSideboard,index);
        myPlayer.setCurrentPick(null);
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws RuntimeException{
        myPlayer.setCurrentPick(myPlayer.getShip().getSideboard().get(index).get());
    }

    @Override
    public void reportDiscart(int component_id, PlayerColor color) throws RuntimeException {
        if(color.equals(myPlayer.getColor())){
            game.addSeenComponent(myPlayer.getCurrentPick());
            myPlayer.setCurrentPick(null);
        }
        else{
            game.addSeenComponent(buildComponent(component_id));
        }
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
