package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.*;

public class FirstFlight extends Game{
    public FirstFlight(){
        super();
        this.type = "FirstFlight";
        
        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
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
}
