package it.polimi.ingsw.app.server.model.player;

public class Rocket {
    private int position;
    private PlayerColor color;

    public Rocket(PlayerColor color){
        this.color = color;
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
