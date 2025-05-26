package it.polimi.ingsw.app.CLI_CLIENT.game;


import it.polimi.ingsw.app.CLI_CLIENT.FlightBoard;
import it.polimi.ingsw.app.CLI_CLIENT.player.Player;
import it.polimi.ingsw.app.CLI_CLIENT.player.PlayerColor;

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
    public void addPlayer(String nickname, PlayerColor color){
        boolean[][] constraints = {
                {false, false, true, false, true, false, false},
                {false, true, true, true, true, true, false},
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},
                {true, true, true, false, true, true, true}
        };
        Player player = new Player(color, nickname,constraints);
        active_players.add(player);
        starting_player.put(color, player);
    }

    public void componentToSideBoard(PlayerColor color){
        Player target = starting_player.get(color);
        target.toSideBoard(target.getCurrentPick());
    }

    public void componentFromSideBoard(PlayerColor color,int index){
        Player target = starting_player.get(color);
        target.fromSideBoard(index);
    }


}
