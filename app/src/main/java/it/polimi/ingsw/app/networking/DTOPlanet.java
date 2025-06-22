package it.polimi.ingsw.app.networking;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.app.server.model.cards.Planet;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class DTOPlanet implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private boolean isOccupied;
    private PlayerColor color;
    private List<Integer> goods;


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

    @JsonCreator
    public DTOPlanet(@JsonProperty("isOccupied") Boolean isOccupied,
                     @JsonProperty("color") PlayerColor color,
                     @JsonProperty("goods")List<Integer> goods) {
        this.isOccupied = isOccupied;
        this.color = color;
        this.goods = goods;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public PlayerColor getColor() {
        return color;
    }

    public List<Integer> getGoods() {
        return Collections.unmodifiableList(goods);
    }
}
