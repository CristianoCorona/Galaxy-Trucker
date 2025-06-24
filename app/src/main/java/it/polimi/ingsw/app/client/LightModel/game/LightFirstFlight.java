package it.polimi.ingsw.app.client.LightModel.game;

import it.polimi.ingsw.app.client.LightModel.LightFlightBoard;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.server.model.player.PlayerColor;


public class LightFirstFlight extends LightGame {
    private final int hourglass_flips = 1;
    private final int tracksize = 18;
    private final int[] starting_positions = {0, 1, 2, 4};
    public LightFirstFlight(){
        super();
        this.type = "FirstFlight";
        hourglass = new LightHourGlass(hourglass_flips);
        flightboard = new LightFlightBoard(tracksize, starting_positions);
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
        LightPlayer player = new LightPlayer(color,nickname,constraints);
        active_players.add(player);
        starting_player.put(color, player);
    }

    @Override
    public void componentToSideBoard(PlayerColor color) {
    }

    @Override
    public void componentFromSideBoard(PlayerColor color, int index) {
    }

    @Override
    public boolean isFirstFlight() { return true;}
}
