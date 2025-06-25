package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.cards.ContextType;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

public class EffectUpdater {
    private final List<VirtualClient> clients; //TODO devono essere i client sia RMI che Socket
    private final Game game;
    private static final Queue<ContextType> happened = new ArrayDeque<>();
    private static Map<PlayerColor,Integer> criterionResult = new HashMap<>();
    private static Map<PlayerColor, Component> hitComponent = new HashMap<>();


    public EffectUpdater(List<VirtualClient> clients,Game game) {
        this.clients = clients;
        this.game = game;
    }

    public static void enqueueContextType(ContextType contextType){
        happened.add(contextType);
    }

    public static void setCriterionResult(Map<PlayerColor,Integer> results){ criterionResult = results;}

    public static void setHitComponent(Map<PlayerColor,Component> targets){ hitComponent = targets;}

    public void updateEffect(){
        while(!happened.isEmpty()) {
            happened.poll().updateEffect(this);
        }
    }

    public void updateSetup(){ //TODO in teoria lavora solo sul context, già aggiornato di suo

    }
    public void updateShow(){

    }

    public void updateCriterion(){
        for (VirtualClient client : clients) {
            try {
                client.reportBasicCriterion(criterionResult); //it will update the LightModel with these results, computed during this phase in the Card; Observer-Like behavior
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void updateAttack(){ //TODO forse non è necessario
        //aggiorna components target
        Map<PlayerColor,Integer[]> dtoHitComponent = new HashMap<>();
        for(PlayerColor col : hitComponent.keySet()){
            Integer[] componentCoords = new Integer[2];
            componentCoords[0] = hitComponent.get(col).getRow();
            componentCoords[1] = hitComponent.get(col).getCol();
            dtoHitComponent.put(col,componentCoords);
        }
        //aggiorna situazione delle shipSafe
        Map<PlayerColor, Boolean> safety = new HashMap<>();
        for (PlayerColor col : game.getActive_players().stream().map(p->p.getRocket().getColor()).toList()) {
            safety.put(col, game.getPlayerFromColor(col).getShipSafe());
        }
        for (VirtualClient client : clients) {
            try {
                client.updateHitComponents(dtoHitComponent);
                client.reportShipSafe(safety);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    //updateChoiceResult(PlayerColor color, int result, int row_, )
    public void updateChoice(){ //TODO aggiorna applicando l'effetto della scelta
        /*switch(game.getContext().getChoice()){
            case BATTERY_CHOICE -> {
                for (Player p: game.getContext().getPlayersInvolved()){
                    for(VirtualClient client : clients){
                        if(game.getContext().getCurrentCriterion())
                            client.updateChoiceResult();
                    }
                }
            }
            case CREW_CHOICE -> {}
            case GOODS_CHOICE -> {}
            case LANDINGPLANET_CHOICE -> {}
            case YESORNO_CHOICE -> {}
            default -> {} // we should never find ourself in this situation
        }*/
    }

    public void updatePenalty(){ //TODO aggiorna applicando la penalità
        switch(game.getContext().getCurrentPenalty().getPenaltyType()){
            case HIT -> {
                //Updating validShips
                Map<PlayerColor,Boolean> valid = new HashMap<>();
                for(PlayerColor col: hitComponent.keySet()){
                    valid.put(col,game.getPlayerFromColor(col).isValidShip());
                }
                //Updating destroyed components
                for(VirtualClient client : clients) {
                    for (PlayerColor col : hitComponent.keySet()) {
                        Component comp = hitComponent.get(col);
                        try {
                            client.updateComponent(col, -1, comp.getRow(), comp.getCol(), Orientation.NORTH);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    try{
                        client.reportValidShips(valid);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            case FLIGHT_DAYS -> {
                Map<PlayerColor, Integer[]> rocketPositions = new HashMap<>();
                for (Player player : game.getActive_players()) {
                    Integer[] pos_arr = new Integer[2];
                    pos_arr[0] = player.getRocket().getPosition();
                    pos_arr[1] = player.getPosition();
                    rocketPositions.put(player.getRocket().getColor(), pos_arr);
                }
                for (VirtualClient client : clients) {
                    try {
                        client.updateRocketPositions(rocketPositions);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            default -> {}
        }
    }

    public void updateReward(){ //TODO aggiorna dando la ricompensa

        Map <PlayerColor,Integer> credits = new HashMap<>();
        Map <PlayerColor,Integer[]> rocketPositions = new HashMap<>();

        for (Player player : game.getActive_players()){
            Integer[] pos_arr = new Integer[2]; //Array containing 1) rocket position on the board 2)player position in the game
            credits.put(player.getRocket().getColor(), player.getCredits());
            pos_arr[0] = player.getRocket().getPosition();
            pos_arr[1] = player.getPosition();
            rocketPositions.put(player.getRocket().getColor(), pos_arr);
        }

        for(VirtualClient client : clients){
            try {
                client.updateRocketPositions(rocketPositions);
                client.updateCredits(credits);
                //TODO ragiona con i goods! In teoria c'è la goods choice di mezzo -> l'update arriva a seguito di quello
            } catch (IOException e){
                throw new RuntimeException(e);
            }
        }
    }

    public void updateEnd(){ //TODO aggiorna con i giocatori che hanno perso

        Map <PlayerColor,Integer[]> rocketPositions = new HashMap<>(); //if anyone ahs lost, he has been removed from board

        for (Player player : game.getActive_players()){
            Integer[] pos_arr = new Integer[2]; //Array containing 1) rocket position on the board 2)player position in the game
            pos_arr[0] = player.getRocket().getPosition();
            pos_arr[1] = player.getPosition();
            rocketPositions.put(player.getRocket().getColor(), pos_arr);
        }

        for(VirtualClient client : clients){
            try {
                client.updatePlayers(game.getActive_players().stream().map(p -> p.getRocket().getColor()).toList());
                client.updateRocketPositions(rocketPositions);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
