package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.networking.EffectUpdater;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.LifeSupportSystem;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        public void apply(Game game, List<Player> penalized, HashMap<PlayerColor, Component> targets) {
            Map<PlayerColor,Component> destroyed = new HashMap<>();
            for (Player player : penalized) {
                if (!player.getShipSafe()) {
                    Component target = targets.get(player.getRocket().getColor());
                    player.getShip().destroyComponent(target.getRow(), target.getCol());
                    destroyed.put(player.getRocket().getColor(),target);
                }
            }
            EffectUpdater.setHitComponent(destroyed); //to report destroyed component via observer
            if(State.VALIDATION.canAdvance(game)){ //every ship is valid (covers also if penalized is empty --> everyone will still have a valid ship
               game.getContext().getCurrentCard().effect(); //we can move to the next hit (->setUp set by the card before calling this method)
            } else { //some player needs to validate (shipValid set in checkShip)
                game.updatePreviousState(); //Prev: Flight -> ResolvingCard
                game.setState(State.VALIDATION);
            }
        }

    };

        public void apply(Game game, List<Player> penalized, int penalty) {
            return;
        }
        public void apply(Game game, List<Player> penalized, HashMap<PlayerColor, Component> targets) {
            return;
        }
        public void setCorrectChoice(Context context){return;}


}
