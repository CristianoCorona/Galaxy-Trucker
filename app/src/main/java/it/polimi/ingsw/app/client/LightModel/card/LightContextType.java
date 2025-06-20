package it.polimi.ingsw.app.client.LightModel.card;


import it.polimi.ingsw.app.server.model.cards.Context;

public enum LightContextType { //TODO si potrebbe usare il ContextType normale, è solo un visitor
    SETUP{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().setUp();
        }
    },
    SHOW{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().show();
        }
    },
    CRITERION{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().criterion();
        }
    },
    ATTACK{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().attack();
        }
    },
    CHOICE{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().choice();
        }
    },
    PENALTY{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().penalty();
        }
    },
    REWARD{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().reward();
        }
    },
    END{
        @Override
        public void display(LightContext context) {
            context.getCurrentCard().end();
        }
    };



    public abstract void display(LightContext context);
}
