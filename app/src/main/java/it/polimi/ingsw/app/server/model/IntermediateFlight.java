package it.polimi.ingsw.app.server.model;

import java.util.Collections;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.ArrayList;

import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.*;

public class IntermediateFlight extends Game{
    private final int hourglass_flips = 2;
    private final int tracksize = 18;
    private final int[] starting_positions = {0, 1, 2, 4};
    public IntermediateFlight(){
        super();
        this.type = "IntermediateFlight";
        hourglass = new HourGlass(hourglass_flips);
        flightboard = new FlightBoard(tracksize, starting_positions);
    }

   @Override
   public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc{
       super.addPlayer(nickname, color);
       if(starting_player.containsKey(color) || starting_player.size()>4)
           throw new NoMoreSpaceExc();

       boolean[][] constraints = {
           {false, false, true, false, true, false, false},
           {false, true, true, true, true, true, false},
           {true, true, true, true, true, true, true},
           {true, true, true, true, true, true, true},
           {true, true, true, false, true, true, true}
       };
       Player player = new Player(nickname, color, constraints);
       active_players.add(player);
       starting_player.put(color, player);
   }

   @Override
   public void componentToSideBoard(PlayerColor color) throws HandEmptyExc ,NoMoreSpaceExc, WrongItemExc{
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        try {
            target.toSideBoard(target.getCurrentPick());
        } 
        catch(HandEmptyExc e){
            throw e;
        }
        catch(NoMoreSpaceExc e){
            throw e;
        }
        catch (WrongItemExc e) {
            throw e;
        }
   }

   @Override
   public void componentFromSideBoard(PlayerColor color, int index) throws InvalidSpaceExc, HandFullExc, AlreadyFinishedExc{
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        try {
            target.fromSideboard(index);
        } 
        catch(HandFullExc e){
            throw e;
        }
        catch(InvalidSpaceExc e){
            throw e;
        }
        catch(AlreadyFinishedExc e){
            throw e;
        }
   }

   @Override
   public void scryPrepDeck(PlayerColor color, int index) throws HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
       if (!starting_player.containsKey(color))
           throw new IllegalArgumentException("This color is not in the game");

       Player target = starting_player.get(color);

       if(!active_players.contains(target))
           throw new IllegalArgumentException("This player is not active");

       if(target.getFullHand())
           throw new HandFullExc();
       if(target.isShipReady())
           throw new AlreadyFinishedExc();

       try {
           ArrayList<Card> scry_deck = flightboard.getScryDeck(index);
           target.setScryDeck(scry_deck);
           target.setDeckIndex(index);
       } 
       catch (DeckAlreadyTakenExc e) {
           throw e;
       }
       catch (IllegalArgumentException e){
           throw e;
       }

   }

   @Override
   public void stopScrying(PlayerColor color) throws HandEmptyExc, WrongItemExc {
       if (!starting_player.containsKey(color))
           throw new IllegalArgumentException("This color is not in the game");

       Player target = starting_player.get(color);

       if(!active_players.contains(target))
           throw new IllegalArgumentException("This player is not active");

       if(!target.getFullHand())
           throw new HandEmptyExc();
       if(target.getScryDeck().isEmpty())
           throw new WrongItemExc();

       ArrayList<Card> aux = target.getScryDeck().get();
       flightboard.setScryDeck(aux, target.getDeckIndex());
       target.setScryDeck(null);
       target.setDeckIndex(-1);
   } 

   @Override
   public void shufflePlayDeck() throws IllegalStateException{
       if(curr_state != State.PREPARING_FLIGHT)
           throw new IllegalStateException();
       ArrayList<Card> aux = new ArrayList<>(flightboard.getPlayDeck());
       aux.addAll(flightboard.getScryDeck(0));
       flightboard.setScryDeck(null, 0);
       aux.addAll(flightboard.getScryDeck(1));
       flightboard.setScryDeck(null, 1);
       aux.addAll(flightboard.getScryDeck(2));
       flightboard.setScryDeck(null, 2);

       Collections.shuffle(aux);
       Deque<Card> playdeck = new ArrayDeque<>(aux);
       flightboard.setPlayDeck(playdeck);
   }

   @Override
   public void assignPodiumBonus() throws IllegalStateException {
       if(curr_state != State.ENDGAME)
           throw new IllegalStateException();
       for (Player player : active_players) {
           int position = player.getPosition();
           if(position > 0)
               player.addCredits((5 - position)<<1);
       }
   }

   @Override
   public void assignBestShipBonus() throws IllegalStateException {
       if(curr_state != State.ENDGAME)
           throw new IllegalStateException();
       Player winner = null;
       int exposed;
       int currmin = 5000;
       for (Player player : active_players) {
           if(player.getPosition() > 0){
               exposed = player.countExposedConnectors();
               if(exposed < currmin){
                   currmin = exposed;
                   winner = player;
               }
           }
       }
       if(winner != null)
           winner.addCredits(4);
   }
}
