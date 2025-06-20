package it.polimi.ingsw.app.client.LightModel.card;



public enum LightContextType {
    SETUP{
        public void action(LightContext context) {
            context.getCurrentCard().setUp();
        }
    },
    SHOW{
        public void action(LightContext context) {
            context.getCurrentCard().show();
        }
    },
    CRITERION{
        public void action(LightContext context) {
            context.getCurrentCard().criterion();
        }
    },
    ATTACK{
        public void action(LightContext context) {
            context.getCurrentCard().attack();
        }
    },
    CHOICE{
        public void action(LightContext context) {
            context.getCurrentCard().choice();
        }
    },
    PENALTY{
        public void action(LightContext context) {
            context.getCurrentCard().penalty();
        }
    },
    REWARD{
        public void action(LightContext context) {
            context.getCurrentCard().reward();
        }
    },
    END{
        public void action(LightContext context) {
            context.getCurrentCard().end();
        }
    };
}
