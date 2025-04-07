package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;

public class IntermediateFlight extends Game{
    public IntermediateFlight(){
        super();
        this.type = "IntermediateFlight";

        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
    }

   @Override
   public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc{
       if(starting_player.containsKey(color) || !active_players.contains(color) || starting_player.size()>4)
           throw new NoMoreSpaceExc();

       boolean[][] constraint = {
           {false, false, true, false, true, false, false},
           {false, true, true, true, true, true, false},
           {true, true, true, true, true, true, true},
           {true, true, true, true, true, true, true},
           {true, true, true, false, true, true, true}
       };
       Player player = new Player(nickname, color, constraint);
       active_players.add(color);
       starting_player.put(color, player);
   }
}
