package it.polimi.ingsw.app.client.LightModel.card;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.server.model.player.PlayerColor;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LightContext {
    private final LightGame game;
    private List<LightPlayer> playersInvolved;
    private List<LightPlanet> availablePlanets;
    private LightChoice currChoice;
    private LightHit incomingHit;
    private LightCriterionType currentCriterion;
    private LightPenaltyType currentPenaltyType;
    private List<LightGoodsType> currentReward;
    private LightContextType currentContextType;
    private LightCard currentCard;
    private Map<PlayerColor, LightComponent> hitComponents;

    public LightContext(LightGame game) {
        this.game = game;
        playersInvolved = new ArrayList<>();
        availablePlanets = new ArrayList<>();
        currChoice = null;
        incomingHit = null;
        currentCriterion = null;
        currentPenaltyType = null;
        currentReward = new ArrayList<>();
        currentContextType = LightContextType.SETUP;
        currentCard = null;
    }

    public List<LightPlayer> getPlayersInvolved() {
        return playersInvolved;
    }

    public void setPlayersInvolved(List<LightPlayer> playersInvolved) {
        this.playersInvolved = playersInvolved;
    }


    public List<LightPlanet> getAvailablePlanets() {
        return availablePlanets;
    }

    public void setAvailablePlanets(List<LightPlanet> availablePlanets) {
        this.availablePlanets = availablePlanets;
    }

    public LightChoice getCurrChoice() {
        return currChoice;
    }

    public void setCurrChoice(LightChoice currChoice) {
        this.currChoice = currChoice;
    }

    public LightHit getIncomingHit() {
        return incomingHit;
    }

    public void setIncomingHit(LightHit incomingHit) {
        this.incomingHit = incomingHit;
    }

    public LightCriterionType getCurrentCriterion() {
        return currentCriterion;
    }

    public void setCurrentCriterion(LightCriterionType currentCriterion) {
        this.currentCriterion = currentCriterion;
    }

    public LightPenaltyType getCurrentPenalty() {
        return currentPenaltyType;
    }

    public void setCurrentPenalty(LightPenaltyType currentPenalty) {
        this.currentPenaltyType = currentPenalty;
    }

    public List<LightGoodsType> getCurrentReward() {
        return currentReward;
    }

    public void setCurrentReward(List<LightGoodsType> currentReward) {
        this.currentReward = currentReward;
    }

    public LightContextType getCurrentContextType() {
        return currentContextType;
    }

    public void setCurrentContextType(LightContextType currentContextType) {
        this.currentContextType = currentContextType;
    }

    public LightCard getCurrentCard() {
        return currentCard;
    }

    public void setCurrentCard(LightCard currentCard) {this.currentCard=currentCard; }

    public Map<PlayerColor, LightComponent> getHitComponents() {return hitComponents;}

    public void setHitComponents(Map<PlayerColor, LightComponent> hitComponents) {this.hitComponents = hitComponents;}
}
