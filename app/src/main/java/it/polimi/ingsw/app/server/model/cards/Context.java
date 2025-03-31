package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class Context {
    private final Game game;
    private List<Player> playersInvolved;
    private List<Planet> availablePlanets;
    private Hit incomingHit;
    private CriterionType currentCriterion;
    private PenaltyType currentPenalty;
    private List<GoodsType> currentReward;
    private ContextType currentContextType;
    private Card currentCard;

    public Context(Game game) {
        this.game = game;
        playersInvolved = new ArrayList<>();
        availablePlanets = new ArrayList<>();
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

    public Hit getIncomingHit() {
        return incomingHit;
    }

    public CriterionType getCurrentCriterion() {
        return currentCriterion;
    }
    public PenaltyType getCurrentPenalty() {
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

    public void setIncomingHit(Hit incomingHit) {
        this.incomingHit = incomingHit;
    }

    public void setCurrentCriterion(CriterionType currentCriterion) {
        this.currentCriterion = currentCriterion;
    }

    public void setCurrentPenalty(PenaltyType currentPenalty) {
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
        incomingHit = null;
        currentCriterion = null;
        currentPenalty = null;
        currentReward.clear();
        currentContextType = ContextType.SETUP;
        currentCard = null;
    }

    public HashMap<Player,Integer> evaluateCriterion(){
        HashMap<Player,Integer> results = new HashMap<>();
        for(Player player : playersInvolved){
            results.put(player,player.computeCriterion(currentCriterion));
        }
        return results;
    }

}
