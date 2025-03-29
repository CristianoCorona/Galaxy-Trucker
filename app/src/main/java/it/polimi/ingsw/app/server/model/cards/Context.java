package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public enum Context {
    SHOW{
        @Override
        public void action() {

        }
    },
    ATTACK{
        @Override
        public void action() {

        }
    },
    CHOICE{
        @Override
        public void action() {

        }
    },
    PENALTY{
        @Override
        public void action() {

        }
    },
    REWARD{
        @Override
        public void action() {

        }
    },
    END{
        @Override
        public void action() {

        }
    };

    private HashMap<PlayerColor,Boolean> playersInvolved;
    private List<Planet> availablePlanets;
    private Hit incomingHit;
    private Criterion currentCriterion;
    private Penalty currentPenalty;
    private List<GoodsType> currentReward;

    public abstract void action();

}
