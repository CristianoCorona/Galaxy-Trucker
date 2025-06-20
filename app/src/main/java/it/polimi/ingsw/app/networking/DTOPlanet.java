package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.cards.Planet;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DTOPlanet implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final boolean isOccupied;
    private final PlayerColor color;
    private final List<Integer> goods;


    public DTOPlanet(Planet planet) {
        if(planet.getPlayer().isPresent()){
            isOccupied = true;
            color = planet.getPlayer().get().getRocket().getColor();
        }
        else{
            isOccupied = false;
            color = null;
        }

        goods = new ArrayList<>();
        for(GoodsType good : planet.getGoods()){
            goods.add(good.ordinal());
        }
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public PlayerColor getColor() {
        return color;
    }

    public List<Integer> getGoods() {
        return goods;
    }
}
