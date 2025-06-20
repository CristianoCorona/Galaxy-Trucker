package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DTOContext implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    final int contextType;
    final String currentCard; //immagine della carta, la identifica
    final List<PlayerColor> involved;
    final List<DTOPlanet> availablePlanets;
    final int currChoice;
    final Hit incomingHit;
    final int currentCriterionType;
    final int currentPenaltyType;
    final List<Integer> currentReward;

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
        return availablePlanets;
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
        return currentReward;
    }

    public int getCurrentContextType() {return contextType; }

    public String getCurrentCard() {
        return currentCard;
    }
}
