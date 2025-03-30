package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.ShieldGenerator;
import it.polimi.ingsw.app.server.model.components.connectors.Connector;
import it.polimi.ingsw.app.server.model.components.connectors.SmoothSide;
import it.polimi.ingsw.app.server.model.player.Player;

public enum HitType {
    SMALL_METEOR{
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            if(target.getConnectorByOrientation().equals(new SmoothSide())){ //todo: implement
                return false;
            }
            else return (player.hasBatteries() && player.hasComponentOriented(ShieldGenerator.class, orientation));
        }
    }, LARGE_METEOR{

    }, SMALL_CANNON{

    }, LARGE_CANNON{

    };

    public abstract boolean requiresChoice(Player player, Component target, Orientation orientation);
}