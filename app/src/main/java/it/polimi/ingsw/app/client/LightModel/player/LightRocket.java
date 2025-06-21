package it.polimi.ingsw.app.client.LightModel.player;

import it.polimi.ingsw.app.server.model.player.PlayerColor;

;

public class LightRocket {
    private int position;
    private PlayerColor color;
    private LightPlayer player;

    public LightRocket(LightPlayer player, PlayerColor color) {
        this.player = player;
        this.color = color;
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

    public LightPlayer getPlayer() {
        return player;
    }
}
