package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.*;

public enum State{
    SET_UP{
        @Override
        public boolean canAdvance(Game game) {
            if(game.starting_player.size() > 1)
                return true;
            return false;
        }
        @Override
        public void advanceAndStart(Game game) {
            game.updatePreviousState();
            game.setState(State.ASSEMBLING);
            // initialize components (with a game function to use polimorfism)
            // initialize decks (with a game function to use polimorfism)
            // TODO show changes to view (need to draw Assembling stuff)
        }
    }, 
    ASSEMBLING{
        @Override
        public boolean canAdvance(Game game) {
            for (Player player: game.active_players) {
                if(!player.isShipReady()) 
                    return false;
            }
            return true;
        }
        @Override
        public void advanceAndStart(Game game) {
            game.secret_components.clear();
            game.seen_components.clear();
            game.updatePreviousState();
            game.setState(State.VALIDATION);
            // TODO need to call checkLegal() for each player and then show changes to view
        }
    }, 
    VALIDATION{
        @Override
        public boolean canAdvance(Game game) {
            for (Player player : game.active_players){
               if(!player.isValidShip())
                   return false;
            }
            return true;
        }
        @Override
        public void advanceAndStart(Game game) {
            // TODO Auto-generated method stub
            game.updatePreviousState();
            game.setState(State.PREPARING_FLIGHT);
        }
    }, 
    PREPARING_FLIGHT{
        @Override
        public boolean canAdvance(Game game) {
            // TODO Auto-generated method stub
            // only if i placed every counter i needed to
        }
        @Override
        public void advanceAndStart(Game game) {
            // TODO Auto-generated method stub
            // mix every deck in one single play deck
        }
    }, 
    FLIGHT{
        @Override
        public boolean canAdvance(Game game) {
            // TODO Auto-generated method stub
        }
        @Override
        public void advanceAndStart(Game game) {
            // TODO Auto-generated method stub
        }
    }, 
    RESOLVING_CARD{
        @Override
        public boolean canAdvance(Game game) {
            // TODO Auto-generated method stub
        }
        @Override
        public void advanceAndStart(Game game) {
            // TODO Auto-generated method stub
        }
    }, 
    ENDGAME{
        @Override
        public boolean canAdvance(Game game) {
            // TODO Auto-generated method stub
        }
        @Override
        public void advanceAndStart(Game game) {
            // TODO Auto-generated method stub
        }
    };

    public abstract boolean canAdvance(Game game); 
    public abstract void advanceAndStart(Game game);
} 
