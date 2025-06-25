package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.networking.DTOPlanet;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.List;
import java.util.stream.Collectors;

public class LightPlanet {
    private boolean isOccupied;
    private PlayerColor color;
    private List<LightGoodsType> goods;


    @JsonCreator
    public LightPlanet(@JsonProperty("goods") List<String> goodsStrings){
        isOccupied = false;
        PlayerColor color = null;
        this.goods = goodsStrings.stream()
                .map(String::toUpperCase)
                .map(LightGoodsType::valueOf)
                .collect(Collectors.toList());
    }


    public LightPlanet(DTOPlanet planet) {
        if(planet.isOccupied()){
            this.isOccupied = true;
            this.color = planet.getColor();
        }
        else{
            this.isOccupied = false;
            this.color = null;
        }

        goods = planet.getGoods().stream().map(idx -> LightGoodsType.values()[idx]).toList();

    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }

    public PlayerColor getColor() {
        return color;
    }

    public void setColor(PlayerColor color) {
        this.color = color;
    }

    public List<LightGoodsType> getGoods() {
        return goods;
    }

    public void setGoods(List<LightGoodsType> goods) {
        this.goods = goods;
    }
}
