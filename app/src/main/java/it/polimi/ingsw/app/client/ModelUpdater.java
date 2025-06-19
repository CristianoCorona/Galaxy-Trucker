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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ModelUpdater implements VirtualClient {
    private LightGame game;
    private LightPlayer myPlayer; //set by Client class
    private String gameType;
    private String host;
    private JsonNode componentsRoot;
    private JsonNode cardsNode;

    public ModelUpdater() {
        try {
            InputStream componentsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json");
            InputStream cardsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Card.json");
            ObjectMapper mapper = new ObjectMapper();
            componentsRoot = mapper.readTree(componentsFile);
            cardsNode = mapper.readTree(cardsFile);
            if (componentsFile == null) {
                throw new RuntimeException("File components.json non trovato nel classpath");

            } else if (cardsFile == null) {
                throw new RuntimeException("File card.json non trovato nel classpath");
            }
        } catch (RuntimeException e) {
            System.err.println("Error while configuring Json files");
        }
        catch (IOException e){
            throw new RuntimeException("Error while configuring Json files");
        }
    }


    private LightComponent buildComponent(int componentID){
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode componentNode = componentsRoot.get(componentID);
            return mapper.treeToValue(componentNode, LightComponent.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public LightGame getGame(){
        return game;
    }
    public String getHost(){ return host;}
    public String getGameType(){ return gameType;}
    public void setMyPlayer(PlayerColor color){myPlayer = game.getPlayerFromColor(color);}


    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws RuntimeException {
        switch (gameType) {
            case "FirstFlight":
                game = new LightFirstFlight();
                this.gameType = "FirstFlight";
                break;
            case "IntermediateFlight":
                game = new LightIntermediateFlight();
                this.gameType = "IntermediateFlight";
                break;
            default:
                throw new IllegalArgumentException("Invalid game_type");
        }
        game.addPlayer(host,hostColor);
        this.host = host;
    }

    @Override
    public void reportJoinedLobby(Map<String,PlayerColor> players) throws RuntimeException {
        Set<String> nicks = game.getActive_players().stream().map(LightPlayer::getNickname).collect(Collectors.toSet());
        for(String nick: players.keySet()){
            if(!nicks.contains(nick)){
                game.addPlayer(nick,players.get(nick));
            }
        }
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws RuntimeException {//TODO da capire
        System.out.println("Welcome back "+ nickname + "!");
    }

    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws RuntimeException {
        game.clearSeenComponentFromID(component_id); //if it's a pick from seen, we remove the component from there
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
        if(component_id ==-1){ //distruzione
            game.getPlayerFromColor(color).getShip().setComponent(x,y,null);
            return;
        }
        //altrimenti, piazzamento
        LightComponent component = buildComponent(component_id);
        component.setOrientation(orientation);
        game.getPlayerFromColor(color).getShip().setComponent(x,y,component);
        if(color.equals(myPlayer.getColor())){ //se è un mio placement, svuoto la mano
            myPlayer.setCurrentPick(null);
        }
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RuntimeException{
        LightComponent toSideboard = myPlayer.getCurrentPick();
        myPlayer.toSideBoard(toSideboard,index);
        myPlayer.setCurrentPick(null);
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws RuntimeException{
        myPlayer.setCurrentPick(myPlayer.getShip().componentFromSideboard(index));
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
        finished.setShipReady(true);
        game.getFlightboard().setRocket(finished.getRocket(),position);
    }

    @Override
    public void reportValidShips(Map<PlayerColor, Boolean> valid) throws RuntimeException {
        for(PlayerColor color : valid.keySet()){
            game.getPlayerFromColor(color).setValidShip(valid.get(color));
        }
    }

    @Override
    public void reportError(String error) throws RuntimeException{
    }
}
