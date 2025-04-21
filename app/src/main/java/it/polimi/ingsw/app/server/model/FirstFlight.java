package it.polimi.ingsw.app.server.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.ArrayDeque;

import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.*;

public class FirstFlight extends Game{
    private final int hourglass_flips = 1;
    private final int tracksize = 24;
    private final int[] starting_positions = {0, 1, 3, 6};
    public FirstFlight(){
        super();
        this.type = "FirstFlight";
        hourglass = new HourGlass(hourglass_flips);
        flightboard = new FlightBoard(tracksize, starting_positions);
   }

   @Override
   public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc{
       super.addPlayer(nickname, color);
       if(starting_player.containsKey(color) || starting_player.size()>4)
           throw new NoMoreSpaceExc();

       boolean[][] constraints = {
           {false, false, false, true, false, false, false},
           {false, false, true, true, true, false, false},
           {false, true, true, true, true, true, false},
           {false, true, true, true, true, true, false},
           {false, true, true, false, true, true, false}
       };
       Player player = new Player(nickname, color, constraints);
       active_players.add(player);
       starting_player.put(color, player);
   }

   @Override
   public void componentToSideBoard(PlayerColor color) throws HandEmptyExc, NoMoreSpaceExc, WrongItemExc{} //there's no sideboard
   @Override
   public void componentFromSideBoard(PlayerColor color, int index) throws InvalidSpaceExc, HandFullExc{} //there's no sideboard

   @Override
   public void scryPrepDeck(PlayerColor color, int index) throws HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {}
   @Override
   public void stopScrying(PlayerColor color) throws HandEmptyExc, WrongItemExc {}

   @Override
   public void shufflePlayDeck() throws IllegalStateException{
       if(curr_state != State.PREPARING_FLIGHT)
           throw new IllegalStateException();
       ArrayList<Card> aux = new ArrayList<>(flightboard.getPlayDeck());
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
               player.addCredits(5 - position);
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
           winner.addCredits(2);
   }
}
