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
            if (game.flightboard.getPlayDeck().isEmpty())
                return true;
            return false;
        }
        @Override
        public void advanceAndStart(Game game){
            // Maybe set isReady to false to indicate if a player want to see the next endgame bonus
            game.updatePreviousState();
            game.setState(State.ENDGAME);
        }
    }, 
    RESOLVING_CARD{
        @Override
        public boolean canAdvance(Game game){
            return true; // can alway advance
                         // anyway i dont have an indicator to know if the card is resolved
        }
        @Override
        public void advanceAndStart(Game game){
            game.updatePreviousState();
            game.setState(State.FLIGHT);
        }
    }, 
    ENDGAME{
        @Override
        public boolean canAdvance(Game game){
            return true; // Should be able to finish the game at any time
        }
        @Override
        public void advanceAndStart(Game game){
            // Should finish this particular game
        }
    };

    public abstract boolean canAdvance(Game game); 
    public abstract void advanceAndStart(Game game);
} 
