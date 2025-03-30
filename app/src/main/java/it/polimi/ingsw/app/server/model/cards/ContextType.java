package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.HashMap;
import java.util.List;

public enum ContextType {
    SETUP{
        @Override
        public void action(Context context) {
            context.getCurrentCard().setUp();
        }
    },
    SHOW{
        @Override
        public void action(Context context) {
            context.getCurrentCard().show();
        }
    },
    CRITERION{
        @Override
        public void action(Context context) {
            context.getCurrentCard().criterion();
        }
    },
    ATTACK{
        @Override
        public void action(Context context) {
            context.getCurrentCard().attack();
        }
    },
    CHOICE{
        @Override
        public void action(Context context) {
            context.getCurrentCard().choice();
        }
    },
    PENALTY{
        @Override
        public void action(Context context) {
            context.getCurrentCard().penalty();
        }
    },
    REWARD{
        @Override
        public void action(Context context) {
            context.getCurrentCard().reward();
        }
    },
    END{
        @Override
        public void action(Context context) {
            context.getCurrentCard().end();
        }
    };



    public abstract void action(Context context);
}
