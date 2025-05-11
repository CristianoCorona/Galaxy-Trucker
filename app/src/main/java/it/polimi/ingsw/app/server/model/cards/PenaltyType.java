package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.*;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public enum PenaltyType {
    FLIGHT_DAYS{
        @Override
        public void apply(Game game, List<Player> penalized, int penalty) {
            for (Player player : penalized) {
                game.getFlightboard().moveBackward(penalty,player.getRocket());
            }
        }
    },
    CREW_LOSS{
        @Override
        public void apply(Game game, List<Player> penalized, int penalty) {
            for (Player player : penalized) {
                player.setChoiceNeeded(true);
            }
            Context context = game.getContext();
            context.setPlayersInvolved(penalized);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.CREW_CHOICE);
        }

        @Override
        public void setCorrectChoice(Context context) {
            context.setChoice(Choice.CREW_CHOICE);
        }
    },
    GOOD_LOSS{
        public void apply(Game game, List<Player> penalized, int penalty) { //todo: you don't get to choose freely what goods to lose!
            for (Player player : penalized) {
                player.setChoiceNeeded(true);
            }
            Context context = game.getContext();
            context.setPlayersInvolved(penalized);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.GOODS_CHOICE);
        }

        @Override
        public void setCorrectChoice(Context context) {
            context.setChoice(Choice.GOODS_CHOICE);
        }
    },
    HIT {
        @Override
        public void apply(Game game, List<Player> penalized, HashMap<Player, Component> targets) {
            for (Player player : penalized) {
                if (!player.isShipReady()) {
                    Component target = targets.get(player);
                    player.getShip().destroyComponent(target.getRow(), target.getCol());
                }
            }
            //todo->state shift to validation + return in SETUP (incrementing count,...)
        }

    };

        public void apply(Game game, List<Player> penalized, int penalty) {
            return;
        }
        public void apply(Game game, List<Player> penalized, HashMap<Player, Component> targets) {
            return;
        }
        public void setCorrectChoice(Context context){return;}


}
