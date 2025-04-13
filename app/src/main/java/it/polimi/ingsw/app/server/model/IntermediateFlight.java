package it.polimi.ingsw.app.server.model;

import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.*;

public class IntermediateFlight extends Game{
    public IntermediateFlight(){
        super();
        this.type = "IntermediateFlight";

        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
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
   public void componentFromSideBoard(PlayerColor color, int index) throws InvalidSpaceExc, HandFullExc, FinishedBuildingExc{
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
        catch(FinishedBuildingExc e){
            throw e;
        }
   }
}
