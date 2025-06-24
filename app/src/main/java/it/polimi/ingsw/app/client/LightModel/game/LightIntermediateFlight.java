package it.polimi.ingsw.app.client.LightModel.game;


import it.polimi.ingsw.app.client.LightModel.LightFlightBoard;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public class LightIntermediateFlight extends LightGame {
    private final int hourglass_flips = 2;
    private final int tracksize = 24;
    private final int[] starting_positions = {0, 1, 3, 6};
    public LightIntermediateFlight(){
        super();
        this.type = "IntermediateFlight";
        hourglass = new LightHourGlass(hourglass_flips);
        flightboard = new LightFlightBoard(tracksize, starting_positions);
    }
    public void addPlayer(String nickname, PlayerColor color){
        boolean[][] constraints = {
                {false, false, true, false, true, false, false},
                {false, true, true, true, true, true, false},
                {true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true},
                {true, true, true, false, true, true, true}
        };
        LightPlayer player = new LightPlayer(color, nickname,constraints);
        active_players.add(player);
        starting_player.put(color, player);
    }

    public void componentToSideBoard(PlayerColor color){
        LightPlayer target = starting_player.get(color);
        /*target.toSideBoard(target.getCurrentPick());*/
    }

    public void componentFromSideBoard(PlayerColor color, int index){
        LightPlayer target = starting_player.get(color);
        target.fromSideBoard(index);
    }

    @Override
    public boolean isFirstFlight() { return false;}
}
