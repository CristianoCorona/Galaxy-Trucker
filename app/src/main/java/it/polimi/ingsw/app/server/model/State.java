package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.*;

public enum State{
    SET_UP{
        @Override
        public boolean canAdvance(Game game){
            if(game.starting_player.size() > 1)
                return true;
            return false;
        }
        @Override
        public void advanceAndStart(Game game){
            game.setSecretPile();
            game.setDecks();
            // initialize components (with a game function to use polimorfism)
            // initialize decks (with a game function to use polimorfism)
            // TODO show changes to view (need to draw Assembling stuff)
            game.updatePreviousState();
            game.setState(State.ASSEMBLING);
        }
    }, 
    ASSEMBLING{
        @Override
        public boolean canAdvance(Game game) {
            for (Player player: game.active_players){
                if(!player.isShipReady()) 
                    return false;
            }
            return true;
        }
        @Override
        public void advanceAndStart(Game game){
            game.updatePreviousState();
            game.setState(State.VALIDATION);
            game.secret_components.clear();
            game.seen_components.clear();
            for(Player player : game.active_players){
                player.emptySideBoard();
                player.checkShip();
            }
            if(game.curr_state.canAdvance(game))
                game.curr_state.advanceAndStart(game);
        }
    }, 
    VALIDATION{
        @Override
        public boolean canAdvance(Game game){
            for (Player player : game.active_players){
               if(!player.isValidShip())
                   return false;
            }
            return true;
        }
        @Override
        public void advanceAndStart(Game game){
            game.updatePreviousState();
            game.setState(State.PREPARING_FLIGHT);
            for(Player player : game.active_players){
                player.setShipReady(false); // Represents the decision of the player to finish placing or not
                                            // isValidShip represent the fact that all the cabin are full
            }
        }
    }, 
    PREPARING_FLIGHT{
        @Override
        public boolean canAdvance(Game game){
           for (Player player : game.active_players){ 
               if(!player.isShipReady() || !player.isValidShip())
                   return false;
           } 
           return true;
        }
        @Override
        public void advanceAndStart(Game game){
            game.shufflePlayDeck();
            game.updatePreviousState();
            game.setState(State.FLIGHT);
        }
    }, 
    FLIGHT{
        @Override
        public boolean canAdvance(Game game){
            // TODO Auto-generated method stub
            // check if play deck is empty
        }
        @Override
        public void advanceAndStart(Game game){
            // TODO Auto-generated method stub
            // change state to endgame
        }
    }, 
    RESOLVING_CARD{
        @Override
        public boolean canAdvance(Game game){
            // TODO Auto-generated method stub
        }
        @Override
        public void advanceAndStart(Game game){
            // TODO Auto-generated method stub
        }
    }, 
    ENDGAME{
        @Override
        public boolean canAdvance(Game game){
            // TODO Auto-generated method stub
        }
        @Override
        public void advanceAndStart(Game game){
            // TODO Auto-generated method stub
        }
    };

    public abstract boolean canAdvance(Game game); 
    public abstract void advanceAndStart(Game game);
} 
