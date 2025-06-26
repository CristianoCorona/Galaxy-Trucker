package it.polimi.ingsw.app.server.model.cards;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.model.components.GoodsType;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Planet {
    private Player player;
    final private List<GoodsType> goods;

    @JsonCreator
    public Planet(@JsonProperty("goods") List<String> goodsStrings) {
        this.player = null;
        this.goods = goodsStrings.stream()
                .map(String::toUpperCase)
                .map(GoodsType::valueOf)
                .collect(Collectors.toList());
    }

    public Optional<Player> getPlayer() {
        if(player == null){
            return Optional.empty();
        } else
            return Optional.of(player);
    }

    public void setPlayer(Player player) throws InvalidSpaceExc {
        if(this.player != null){
            throw new InvalidSpaceExc();
        }
        this.player = player;
    }

    public List<GoodsType> getGoods() {
        return goods;
    }
}
