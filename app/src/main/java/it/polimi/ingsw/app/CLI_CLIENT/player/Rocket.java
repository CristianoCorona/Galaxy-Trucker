package it.polimi.ingsw.app.CLI_CLIENT.player;

;

public class Rocket {
    private int position;
    private PlayerColor color;
    private Player player;

    public Rocket(Player player, PlayerColor color) {
    }


    public void setPosition(int position) {
        this.position = position;
    }

    public int getPosition() {
        return position;
    }

    public PlayerColor getColor() {
        return color;
    }

    public Player getPlayer() {
        return player;
    }
}
