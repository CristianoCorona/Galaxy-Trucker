package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;

public class FirstFlight extends Game{
    public FirstFlight(){
        super();
        this.type = "FirstFlight";
        
        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
   }

   @Override
   public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc{
       if(starting_player.containsKey(color) || !active_players.contains(color) || starting_player.size()>4)
           throw new NoMoreSpaceExc();

       boolean[][] constraint = {
           {false, false, false, true, false, false, false},
           {false, false, true, true, true, false, false},
           {false, true, true, true, true, true, false},
           {false, true, true, true, true, true, false},
           {false, true, true, false, true, true, false}
       };
       Player player = new Player(nickname, color, constraint);
       active_players.add(color);
       starting_player.put(color, player);
   }
}
