package it.polimi.ingsw.app.server.model.player;

public class Rocket {
    private int position = -1;
    private Player player;
    private PlayerColor color;

    public Rocket(Player player, PlayerColor color){
        this.color = color;
        this.player = player;
    }

    public Player getPlayer(){
        return this.player;
    }
    public void setPosition(int position){
        this.position = position;
    }
    public int getPosition(){
        return position;
    }

    public PlayerColor getColor(){
        return color;
    }
}
