package it.polimi.ingsw.app.server.model;

public enum State{
    SET_UP{
        @Override
        public boolean canAdvance() {
            return super.canAdvance();
        }
    }, 
    ASSEMBLING{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    }, 
    VALIDATION{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    }, 
    PREPARING_FLIGHT{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    }, 
    FLIGHT{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    }, 
    RESOLVING_CARD{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    }, 
    ENDGAME{
        @Override
        public boolean canAdvance() {
            // TODO Auto-generated method stub
            return super.canAdvance();
        }
    };

    public boolean canAdvance(){
        return true;
    }
} 
