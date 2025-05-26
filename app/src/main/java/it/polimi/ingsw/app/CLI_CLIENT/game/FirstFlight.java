package it.polimi.ingsw.app.CLI_CLIENT.game;

import it.polimi.ingsw.app.CLI_CLIENT.FlightBoard;
import it.polimi.ingsw.app.CLI_CLIENT.player.Player;
import it.polimi.ingsw.app.CLI_CLIENT.player.PlayerColor;

public class FirstFlight extends Game {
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
    public void addPlayer(String nickname, PlayerColor color) {
        boolean[][] constraints = {
                {false, false, false, true, false, false, false},
                {false, false, true, true, true, false, false},
                {false, true, true, true, true, true, false},
                {false, true, true, true, true, true, false},
                {false, true, true, false, true, true, false}
        };
        Player player = new Player(color,nickname,constraints);
        active_players.add(player);
        starting_player.put(color, player);
    }

    @Override
    public void componentToSideBoard(PlayerColor color) {
    }

    @Override
    public void componentFromSideBoard(PlayerColor color, int index) {
    }


    
}
