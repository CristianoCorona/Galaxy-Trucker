package it.polimi.ingsw.app.server.model.cards;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.List;
import java.util.Optional;

public class Planet {
    private PlayerColor player; //todo
    final private List<GoodsType> goods; //todo

    public Planet(List<GoodsType> goods) {
        this.player = null;
        this.goods = goods;
    }

    public Optional<PlayerColor> getPlayer() {
        return Optional.of(player);
    }

    public void setPlayer(PlayerColor player) throws InvalidSpaceExc {
        if(this.player != null){
            throw new InvalidSpaceExc();
        }
        this.player = player;
    }

    public List<GoodsType> getGoods() {
        return goods;
    }
}
