package it.polimi.ingsw.app.client;

import com.fasterxml.jackson.databind.InjectableValues;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.app.client.LightModel.card.*;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.client.LightModel.game.LightFirstFlight;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.game.LightIntermediateFlight;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.networking.DTOPlanet;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.io.InputStream;
import java.rmi.RemoteException;
import java.util.*;
import java.util.stream.Collectors;

public class ModelUpdater implements VirtualClient {
    private LightGame game;
    private LightPlayer myPlayer; //set by Client class
    private String gameType;
    private String host;
    private JsonNode componentsRoot;
    private JsonNode cardsRoot;

    public ModelUpdater() {
        try {
            InputStream componentsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/Components.json");
            InputStream cardsFile = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/TestCard.json");
            ObjectMapper mapper = new ObjectMapper();
            componentsRoot = mapper.readTree(componentsFile);
            cardsRoot = mapper.readTree(cardsFile);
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

    private LightCard buildCard(String image) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setInjectableValues(new InjectableValues.Std()
                .addValue(LightGame.class, game)
                .addValue(LightContext.class, game.getContext()) // Assicurati che sia disponibile
        );
        try {
            for(JsonNode cardNode : cardsRoot)
                if (image.equals(cardNode.get("image").asText()))
                    return mapper.treeToValue(cardNode, LightCard.class);
            throw new RemoteException("Card not present");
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
        myPlayer.setFullHand(true);
    }

    @Override
    public void initScryDecks(List<List<String>> scryDecks) throws RuntimeException {
        for(List<String> scryDeck : scryDecks){
            List<LightCard> deck = scryDeck.stream().map(this::buildCard).toList();
            game.getFlightboard().initScryDeck(deck);
        }
    }

    @Override
    public void updateState(State newState) throws RuntimeException {
        game.setPrevState(game.getState());
        game.setState(newState);
        if (game.getPrev_state() == State.ASSEMBLING && !game.isFirstFlight())
            game.getHourGlass().stop();
    }

    @Override
    public void updateComponent(PlayerColor color, int component_id, int x, int y, Orientation orientation) throws RuntimeException{
        if(component_id ==-1){ //distruzione
            game.getPlayerFromColor(color).getShip().destroyComponent(x,y);
            return;
        }
        //altrimenti, piazzamento
        LightComponent component = buildComponent(component_id);
        component.setOrientation(orientation);
        game.getPlayerFromColor(color).getShip().weldComponent(component,x,y);
        if(color.equals(myPlayer.getColor())){ //se è un mio placement, svuoto la mano
            myPlayer.setCurrentPick(null);
            myPlayer.setFullHand(false);
        }
    }

    @Override
    public void reportInsertionToSideboard(int index) throws RuntimeException{
        LightComponent toSideboard = myPlayer.getCurrentPick();
        myPlayer.toSideBoard(toSideboard,index);
        myPlayer.setCurrentPick(null);
        myPlayer.setFullHand(false);
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws RuntimeException{
        myPlayer.setCurrentPick(myPlayer.getShip().componentFromSideboard(index));
        myPlayer.setFullHand(true);
    }

    @Override
    public void reportDiscart(int component_id, PlayerColor color) throws RuntimeException {
        if(color.equals(myPlayer.getColor())){
            game.addSeenComponent(myPlayer.getCurrentPick());
            myPlayer.setCurrentPick(null);
            myPlayer.setFullHand(false);
        }
        else{
            game.addSeenComponent(buildComponent(component_id));
        }
    }

    @Override
    public void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws RuntimeException{
        game.getHourGlass().flipHourglass();
    }

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws RuntimeException{
        if(color.equals(myPlayer.getColor())){
            myPlayer.setScryDeck(game.getFlightboard().getScryDeck(index).get());
            myPlayer.setFullHand(true);
        }
        game.getFlightboard().setScryDeckAvailable(index,false);
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws RuntimeException{
        if(color.equals(myPlayer.getColor())){
            myPlayer.setScryDeck(null);
            myPlayer.setFullHand(false);
        }
        game.getFlightboard().setScryDeckAvailable(index,true);
    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws RuntimeException{
        LightPlayer finished = game.getPlayerFromColor(color);
        finished.setShipReady(true);
        game.placeRocket(finished,position);
        game.orderActivePlayers();
    }

    @Override
    public void reportValidShips(Map<PlayerColor, Boolean> valid) throws RuntimeException {
        for(PlayerColor color : valid.keySet()){
            game.getPlayerFromColor(color).setValidShip(valid.get(color));
        }
    }

    @Override
    public void fillWithHumans() throws RuntimeException {
        for(LightPlayer p:game.getActive_players()){
            int count = p.getShip().equipeWithHumans();
            p.setValueFromCriterion(LightCriterionType.CREW_NUMBER,count);
        }
    }

    @Override
    public void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws RuntimeException {
        LightPlayer target = game.getPlayerFromColor(color);
        target.getShip().getComponent(row, col).get().setPrimaryInfo(type);
    }

    @Override
    public void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws RuntimeException {
        LightPlayer target = game.getPlayerFromColor(color);
        target.getShip().getComponent(row, col).get().removeUnit(num);
    }

    @Override
    public void updateContext(DTOContext context) throws RuntimeException {
        LightContext lightCont = game.getContext();
        // 1) ContextType
        lightCont.setCurrentContextType(LightContextType.values()[context.getCurrentContextType()]);
        //2) PlayersInvolved
        List<LightPlayer> invPlayers = new ArrayList<>();
        for(PlayerColor col: context.getPlayersInvolved()){
            LightPlayer p = game.getPlayerFromColor(col);
            invPlayers.add(p);
        }
        lightCont.setPlayersInvolved(invPlayers);
        //3) AvailablePlanets
        List<LightPlanet> lightPlans = new ArrayList<>();
        LightPlanet lightPlan;
        for (DTOPlanet planet : context.getAvailablePlanets()){
            lightPlan = new LightPlanet(planet); //TODO da fare con le cards
            lightPlans.add(lightPlan);
        }
        lightCont.setAvailablePlanets(lightPlans);
        //4) Choice
        if(context.getChoice()<0)
            lightCont.setCurrChoice(LightChoice.NO_CHOICE);
        else
            lightCont.setCurrChoice(LightChoice.values()[context.getChoice()]);
        //5) Hit
        LightHit lightHit;
        if(context.getIncomingHit()==null){
            lightHit = null;
        }
        else {
            lightHit = new LightHit(context.getIncomingHit());
        }
        lightCont.setIncomingHit(lightHit);
        //6) CriterionType
        if (context.getCurrentCriterion()<0)
            lightCont.setCurrentCriterion(LightCriterionType.NO_CRITERION);
        else
            lightCont.setCurrentCriterion(LightCriterionType.values()[context.getCurrentCriterion()]);
        //7) Penalty
        if (context.getCurrentPenalty()<0)
            lightCont.setCurrentPenalty(LightPenaltyType.NO_PENALTY);
        else
            lightCont.setCurrentPenalty(LightPenaltyType.values()[context.getCurrentPenalty()]); //TODO serve la classe LightPenalty o basta il type?
        //8) Reward
        if (context.getCurrentReward()!=null) {
            List<LightGoodsType> lightRews = context.getCurrentReward().stream().map(idx -> LightGoodsType.values()[idx]).toList();
            lightCont.setCurrentReward(lightRews);
        } else
            lightCont.setCurrentReward(null);
        //9) Card
        lightCont.setCurrentCard(buildCard(context.getCurrentCard()));
    }

    @Override
    public void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws RuntimeException{
        for(PlayerColor color : criterionResult.keySet()){
            game.getPlayerFromColor(color).setValueFromCriterion(game.getContext().getCurrentCriterion(), criterionResult.get(color));
        }
    }

    @Override
    public void reportImprovedCriterion(PlayerColor color, int result) throws RuntimeException {
        LightPlayer target = game.getPlayerFromColor(color);
        LightCriterionType type = game.getContext().getCurrentCriterion();
        int currCrit = target.getValueFromCriterion(type);
        target.setValueFromCriterion(type,currCrit+result);

    }

    @Override
    public void updateRocketPositions(Map<PlayerColor, Integer[]> rocketPositions) throws RuntimeException {
        Map<LightPlayer,Integer[]> positions = new HashMap<>();
        for(PlayerColor color : rocketPositions.keySet()){
            positions.put(game.getPlayerFromColor(color),rocketPositions.get(color));
        }
        game.getFlightboard().updatePositions(positions);
        game.orderActivePlayers();
    }

    @Override
    public void updateCredits(Map<PlayerColor, Integer> credits) throws RuntimeException {
        for(PlayerColor color : credits.keySet()){
            game.getPlayerFromColor(color).setCredits(credits.get(color));
        }
    }

    @Override
    public void updatePlayers(List<PlayerColor> players) throws RuntimeException {
        for(LightPlayer player : game.getActive_players()){
            if(!players.contains(player.getColor())){
                game.removeActivePlayer(player);
            }
        }
    }

    @Override
    public void updateHitComponents(Map<PlayerColor, Integer[]> hitComponents) throws RuntimeException {
        Map<PlayerColor,LightComponent> toSet = new HashMap<>();
        for(PlayerColor color : hitComponents.keySet()){
            int row = hitComponents.get(color)[0];
            int col = hitComponents.get(color)[1];
            if(game.getPlayerFromColor(color).getShip().getComponent(row,col).isPresent()){
                toSet.put(color,game.getPlayerFromColor(color).getShip().getComponent(row,col).get());
            }
        }
        game.getContext().setHitComponents(toSet);
    }

    @Override
    public void reportShipSafe(Map<PlayerColor, Boolean> shipSafes) throws RuntimeException {
        for(PlayerColor color : shipSafes.keySet()){
            game.getPlayerFromColor(color).setShipSafe(shipSafes.get(color));
        }
    }

    @Override
    public void reportError(String error) throws RuntimeException{
    }
}
