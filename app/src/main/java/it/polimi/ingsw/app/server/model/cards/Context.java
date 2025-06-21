package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.game.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Context {
    private final Game game;
    private List<Player> playersInvolved;
    private List<Planet> availablePlanets;
    private Choice currChoice;
    private Hit incomingHit;
    private CriterionType currentCriterion;
    private Penalty currentPenalty;
    private List<GoodsType> currentReward;
    private ContextType currentContextType;
    private Card currentCard;

    public Context(Game game) {
        this.game = game;
        playersInvolved = new ArrayList<>();
        availablePlanets = new ArrayList<>();
        currChoice = null;
        incomingHit = null;
        currentCriterion = null;
        currentPenalty = null;
        currentReward = new ArrayList<>();
        currentContextType = ContextType.SETUP;
        currentCard = null;
    }

    //Getter

    public List<Player> getPlayersInvolved() {
        return playersInvolved;
    }

    public List<Planet> getAvailablePlanets() {
        return availablePlanets;
    }

    public Choice getChoice() {return currChoice;}

    public Hit getIncomingHit() {
        return incomingHit;
    }

    public CriterionType getCurrentCriterion() {
        return currentCriterion;
    }
    public Penalty getCurrentPenalty() {
        return currentPenalty;
    }

    public List<GoodsType> getCurrentReward() {
        return currentReward;
    }

    public ContextType getCurrentContextType() {
        return currentContextType;
    }

    public Card getCurrentCard() {
        return currentCard;
    }

    //Setter

    public void setPlayersInvolved(List<Player> playersInvolved) {
        this.playersInvolved = playersInvolved;
    }

    public void setAvailablePlanets(List<Planet> availablePlanets) {
        this.availablePlanets = availablePlanets;
    }

    public void setChoice(Choice choice) {currChoice = choice;}

    public void setIncomingHit(Hit incomingHit) {
        this.incomingHit = incomingHit;
    }

    public void setCurrentCriterion(CriterionType currentCriterion) {
        this.currentCriterion = currentCriterion;
    }

    public void setCurrentPenalty(Penalty currentPenalty) {
        this.currentPenalty = currentPenalty;
    }

    public void setCurrentReward(List<GoodsType> currentReward) {
        this.currentReward = currentReward;
    }

    public void setCurrentContextType(ContextType currentContextType) {
        this.currentContextType = currentContextType;
    }

    public void setCurrentCard(Card currentCard) {
        this.currentCard = currentCard;
    }

    public void reset(){
        playersInvolved.clear();
        availablePlanets.clear();
        currChoice = null;
        incomingHit = null;
        currentCriterion = null;
        currentPenalty = null;
        currentReward.clear();
        currentContextType = ContextType.SETUP;
        currentCard = null;
    }

    public HashMap<PlayerColor,Integer> evaluateCriterion(){
        HashMap<PlayerColor,Integer> results = new HashMap<>();
        for(Player player : playersInvolved){
            results.put(player.getRocket().getColor(), player.computeCriterion(currentCriterion));
        }
        return results;
    }

    public void applyPenalty(){
        currentPenalty.apply(playersInvolved);
    }

    public void solveChoice(Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num){
        currChoice.handle(game,player,choice,row_battery,col_battery,row_target,col_target,num);
    }

}
