package it.polimi.ingsw.app.client.LightModel.card;

import it.polimi.ingsw.app.server.model.cards.Context;

public enum LightContextType {
    SETUP{
        public void action(Context context) {
            context.getCurrentCard().setUp();
        }
    },
    SHOW{
        public void action(Context context) {
            context.getCurrentCard().show();
        }
    },
    CRITERION{
        public void action(Context context) {
            context.getCurrentCard().criterion();
        }
    },
    ATTACK{
        public void action(Context context) {
            context.getCurrentCard().attack();
        }
    },
    CHOICE{
        public void action(Context context) {
            context.getCurrentCard().choice();
        }
    },
    PENALTY{
        public void action(Context context) {
            context.getCurrentCard().penalty();
        }
    },
    REWARD{
        public void action(Context context) {
            context.getCurrentCard().reward();
        }
    },
    END{
        public void action(Context context) {
            context.getCurrentCard().end();
        }
    };
}
