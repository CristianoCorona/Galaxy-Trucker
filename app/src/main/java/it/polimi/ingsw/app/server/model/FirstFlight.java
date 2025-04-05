package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.PlayerColor;

public class FirstFlight extends Game{
    public FirstFlight(){
        super();
        this.type = "FirstFlight";
        
        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
   }
   @Override
   public void addPlayer(String nickname, PlayerColor color) {
       // TODO Auto-generated method stub
       super.addPlayer(nickname, color);
       // TODO Auto-generated method stub
       // TODO Initialize player and pass correct board constraint
   }
}
