package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.networking.rmi.EffectUpdater;

import java.util.HashMap;
import java.util.List;

public enum ContextType {
    SETUP{
        @Override
        public void action(Context context) {
            context.getCurrentCard().setUp();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {updater.updateSetup();}
    },
    SHOW{
        @Override
        public void action(Context context) {context.getCurrentCard().show();}

        @Override
        public void updateEffect(EffectUpdater updater) {updater.updateShow();}
    },
    CRITERION{
        @Override
        public void action(Context context) {
            context.getCurrentCard().criterion();
        }
        @Override
        public void updateEffect(EffectUpdater updater) { updater.updateCriterion();}
    },
    ATTACK{
        @Override
        public void action(Context context) {
            context.getCurrentCard().attack();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {
            updater.updateAttack();
        }
    },
    CHOICE{
        @Override
        public void action(Context context) {
            context.getCurrentCard().choice();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {
            updater.updateChoice();
        }
    },
    PENALTY{
        @Override
        public void action(Context context) {
            context.getCurrentCard().penalty();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {
            updater.updatePenalty();
        }
    },
    REWARD{
        @Override
        public void action(Context context) {
            context.getCurrentCard().reward();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {
            updater.updateReward();
        }
    },
    END{
        @Override
        public void action(Context context) {
            context.getCurrentCard().end();
        }

        @Override
        public void updateEffect(EffectUpdater updater) {
            updater.updateEnd();
        }
    };



    public abstract void action(Context context);
    public abstract void updateEffect(EffectUpdater updater);
}
