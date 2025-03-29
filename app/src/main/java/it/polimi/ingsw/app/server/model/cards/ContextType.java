package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;

public enum ContextType {
    SETUP{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().setUp();
        }
    },
    SHOW{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().show();
        }
    },
    CRITERION{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().criterion();
        }
    },
    ATTACK{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().attack();
        }
    },
    CHOICE{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().choice();
        }
    },
    PENALTY{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().penalty();
        }
    },
    REWARD{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().reward();
        }
    },
    END{
        @Override
        public void action(Game game) {
            game.getFlightboard().getCurrentCard().end();
        }
    };



    public abstract void action(Game game);
}
