package it.polimi.ingsw.app.server.model.game;

import java.io.IOException;
import java.io.InputStream;

import it.polimi.ingsw.app.server.model.cards.ContextType;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.player.*;

public enum State{
    SET_UP{
        @Override
        public boolean canAdvance(Game game){
            return game.starting_player.size() > 1;
        }
        @Override
        public void advanceAndStart(Game game){

            try {
                InputStream inputComponents = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/TestComponents.json"); //TODO cambiare per testing o ufficiale (TestComponents vs Components)
                InputStream inputCards = getClass().getResourceAsStream("/it/polimi/ingsw/app/json/TestCard.json"); //TODO cambiare per testing o ufficiale (TestCard vs Card)
                if (inputComponents == null) {
                    throw new RuntimeException("File components.json non trovato nel classpath");

                }
                else if (inputCards == null) {
                    throw new RuntimeException("File card.json non trovato nel classpath");
                }
                game.setSecretPile(inputComponents);
                game.setDecks(inputCards);
            }
            catch(IOException e){
                System.err.println("Error while configuring Json files");
            }

            game.updatePreviousState();
            game.setState(State.ASSEMBLING);
            if(!game.isFirstFlight()){
                game.hourglass.start();
            }
        }
    }, 
    ASSEMBLING{
        @Override
        public boolean canAdvance(Game game) {
            for (Player player: game.active_players){
                if(!player.getShipReady())
                    return false;
            }
            for (Player player: game.active_players){ // TODO Does not convince me
            }
            return true;
        }
        @Override
        public void advanceAndStart(Game game){
            if(!game.isFirstFlight()&&(!game.getHourglass().getTimerEnded()||game.getHourglass().getRemainingFlips()>0)) {
                game.getHourglass().stop();
            }
            game.updatePreviousState();
            game.setState(State.VALIDATION);
            game.secret_components.clear();
            game.seen_components.clear();
            for(Player player : game.active_players){
                player.emptySideBoard();
                player.setShipReady(false);
                //player.checkShip(); already done in Validation.canAdvance (isValidShip calls checkShip)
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
            //Fill central cabins with humans (no choice about it)
            for(Player player : game.active_players){
                if(game.isFirstFlight()){
                    player.setDestroyedComponents(0); //In first flight there's no penalty for component destroyed in Validation
                }
                player.addCrewmate(2,3, Type.HUMAN.ordinal());
                player.isShipEquipped(); //it sets shipReady for the next phase, do not change it!
            }
            if(game.curr_state.canAdvance(game))
                game.curr_state.advanceAndStart(game);
        }
    }, 
    PREPARING_FLIGHT{
        @Override
        public boolean canAdvance(Game game){
            if (game.isFirstFlight()){//
                for (Player player : game.active_players){
                    player.getShip().equipeWithHumans(); //automatically fill the ship with humans
                }
                return true;
            }
           for (Player player : game.active_players){
               if(!player.getShipReady())
                   return false;
           }
           for (Player player: game.active_players){
               player.setShipReady(false);
           }
           return true;
        }
        @Override
        public void advanceAndStart(Game game){
            game.orderActivePlayers();
            game.shufflePlayDeck();
            game.updatePreviousState();
            game.orderActivePlayers();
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
            if(game.getActive_players().isEmpty()){ //everyone lost; we can move to the EndGame
                return true;
            }
            return game.getContext().getCurrentContextType().equals(ContextType.END);
        }
        @Override
        public void advanceAndStart(Game game){
            game.updatePreviousState();
            if(game.getActive_players().isEmpty()){ //we move directly to Endgame //TODO check there if is there any player left to assign bonus
                game.setState(State.ENDGAME);
                return;
            }
            game.setState(State.FLIGHT);
            if (game.getCurr_state().canAdvance(game))
                game.getCurr_state().advanceAndStart(game); // goes to ENDGAME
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
