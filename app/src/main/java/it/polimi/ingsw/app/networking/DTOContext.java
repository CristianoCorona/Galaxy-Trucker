package it.polimi.ingsw.app.networking;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonValue;
import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class DTOContext implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int contextType;
    private String currentCard; //immagine della carta, la identifica
    private List<PlayerColor> involved;
    private List<DTOPlanet> availablePlanets;
    private int currChoice;
    private Hit incomingHit;
    private int currentCriterionType;
    private int currentPenaltyType;
    private List<Integer> currentReward;

    @JsonCreator
    public DTOContext(@JsonProperty("currentCard") String currentCard,
                      @JsonProperty("playersInvolved") List<PlayerColor> involved,
                      @JsonProperty("availablePlanets") List<DTOPlanet> availablePlanets,
                      @JsonProperty("incomingHit") Hit incomingHit,
                      @JsonProperty("currentReward") List<Integer> currentReward,
                      @JsonProperty("choice") int currChoice,
                      @JsonProperty("currentCriterion") int currentCriterionType,
                      @JsonProperty("currentPenalty") int currentPenaltyType,
                      @JsonProperty("currentContextType") int contextType){
        this.contextType = contextType;
        this.currentCard = currentCard;
        this.involved = involved;
        this.availablePlanets = availablePlanets;
        this.currChoice = currChoice;
        this.incomingHit = incomingHit;
        this.currentCriterionType = currentCriterionType;
        this.currentPenaltyType = currentPenaltyType;
        this.currentReward = currentReward;
    }

    public DTOContext(Context context) {
        contextType = context.getCurrentContextType().ordinal();
        currentCard = context.getCurrentCard().getImage();
        involved = context.getPlayersInvolved().stream().map(p -> p.getRocket().getColor()).toList();

        availablePlanets = new ArrayList<>();
        for (Planet planet : context.getAvailablePlanets()){
            availablePlanets.add(new DTOPlanet(planet));
        }

        if(context.getChoice()!=null)
            currChoice = context.getChoice().ordinal();
        else
            currChoice = -1;

        incomingHit = context.getIncomingHit();

        if(context.getCurrentCriterion()!=null)
            currentCriterionType = context.getCurrentCriterion().ordinal();
        else
            currentCriterionType = -1;

        if(context.getCurrentPenalty()!=null)
            currentPenaltyType = context.getCurrentPenalty().getPenaltyType().ordinal();
        else
            currentPenaltyType = -1;

        if(context.getCurrentReward()!=null)
            currentReward = context.getCurrentReward().stream().map(Enum::ordinal).toList();
        else
            currentReward = null;
    }

    public List<PlayerColor> getPlayersInvolved() {
        return involved;
    }

    public List<DTOPlanet> getAvailablePlanets() {
        return Collections.unmodifiableList(availablePlanets);
    }

    public int getChoice() {return currChoice;}

    public Hit getIncomingHit() {
        return incomingHit;
    }

    public int getCurrentCriterion() {return currentCriterionType;}

    public int getCurrentPenalty() {
        return currentPenaltyType;
    }

    public List<Integer> getCurrentReward() {
        return Collections.unmodifiableList(currentReward);
    }

    public int getCurrentContextType() {return contextType; }

    public String getCurrentCard() {
        return currentCard;
    }

    public void setContextType(int contextType) {
        this.contextType = contextType;
    }

    public void setCurrentCard(String currentCard) {
        this.currentCard = currentCard;
    }

    public void setInvolved(List<PlayerColor> involved) {
        this.involved = involved;
    }

    public void setAvailablePlanets(List<DTOPlanet> availablePlanets) {
        this.availablePlanets = availablePlanets;
    }

    public void setCurrentCriterionType(int currentCriterionType) {
        this.currentCriterionType = currentCriterionType;
    }

    public void setCurrentPenaltyType(int currentPenaltyType) {
        this.currentPenaltyType = currentPenaltyType;
    }

    public void setCurrentReward(List<Integer> currentReward) {
        this.currentReward = currentReward;
    }
}

