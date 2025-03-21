package it.polimi.ingsw.app.server.model.cards;
import java.util.Optional;

public class Planet {
    private Optional<PlayerColor> player; //todo
    final private List<GoodsType> goods; //todo

    public Planet(List<Good> goods) {
        this.player = Optional.empty();
        this.goods = goods;
    }

    public Optional<PlayerColor> getPlayer() {
        return player;
    }

    public void setPlayer(Optional<PlayerColor> player) {
        this.player = player;
    }

    public List<Good> getGoods() {
        return goods;
    }
}
