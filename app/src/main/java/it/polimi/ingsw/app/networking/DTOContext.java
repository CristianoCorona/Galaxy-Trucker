package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.List;

public class DTOContext {
    final int contextType;
    final String currentCard; //immagine della carta, la identifica
    final List<PlayerColor> involved;
    final List<Planet> availablePlanets;
    final int currChoice;
    final Hit incomingHit;
    final int currentCriterionType;
    final int currentPenaltyType;
    final List<Integer> currentReward;

    public DTOContext(Context context) {
        contextType = context.getCurrentContextType().ordinal();
        currentCard = context.getCurrentCard().getImage();
        involved = context.getPlayersInvolved().stream().map(p -> p.getRocket().getColor()).toList();
        availablePlanets = context.getAvailablePlanets();
        currChoice = context.getChoice().ordinal();
        incomingHit = context.getIncomingHit();
        currentCriterionType = context.getCurrentCriterion().ordinal();
        currentPenaltyType = context.getCurrentPenalty().getPenaltyType().ordinal();
        currentReward = context.getCurrentReward().stream().map(Enum::ordinal).toList();
    }

    public List<PlayerColor> getPlayersInvolved() {
        return involved;
    }

    public List<Planet> getAvailablePlanets() {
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
