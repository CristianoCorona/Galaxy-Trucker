package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.ShieldGenerator;
import it.polimi.ingsw.app.server.model.components.connectors.Connector;
import it.polimi.ingsw.app.server.model.components.connectors.SmoothSide;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;

public enum HitType {
    SMALL_METEOR{
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            if(target.isSmoothSide(orientation)){
                player.setShipReady(true);
                player.setChoiceNeeded(false);
                return false;
            }
            boolean shielded = false;
            ArrayList<Component> shields = player.getShip().getComponents_map().get("ShieldGenerator");
            for (Component shield : shields) {
                if(shield.getOrientation().equals(orientation)){ //is there a shield well oriented?
                    shielded = true;
                    break;
                }
            }
            if(!shielded||(!player.hasBatteries())) {
                player.setShipReady(false);
                player.setChoiceNeeded(false);
                return false;
            }
            player.setChoiceNeeded(true);//player has to decide if he wants to use his battery
            return true;
        }
    }, LARGE_METEOR{
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            ArrayList<Component> cannons = player.getShip().getComponents_map().get("Cannon");
            for(Component cannon : cannons){
                if(cannon.getOrientation().equals(orientation)) {
                    player.setShipReady(true);
                    player.setChoiceNeeded(false);
                    return false;
                }
            }
            boolean shootable = false;
            cannons = player.getShip().getComponents_map().get("DoubleCannon");
            for (Component doubleCannon : cannons) {
                if(doubleCannon.getOrientation().equals(orientation)){
                    shootable = true;
                    break;
                }
            }
            if(!shootable||(!player.hasBatteries())){
                player.setShipReady(false);
                player.setChoiceNeeded(false);
                return false;
            }
            player.setChoiceNeeded(true);//player has to decide if he wants to use his battery
            return true;
        }

    }, SMALL_CANNON{
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            boolean shielded = false;
            ArrayList<Component> shields = player.getShip().getComponents_map().get("ShieldGenerator");
            for (Component shield : shields) {
                if(shield.getOrientation().equals(orientation)){ //is there a shield well oriented?
                    shielded = true;
                    break;
                }
            }
            if(!shielded||(!player.hasBatteries())) {
                player.setShipReady(false);
                player.setChoiceNeeded(false);
                return false;
            }
            player.setChoiceNeeded(true);//player has to decide if he wants to use his battery
            return true;
        }
    }, LARGE_CANNON{
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            player.setShipReady(false);
            player.setChoiceNeeded(false);
            return false;//the player is cooked
        }
    }/*,SABOTAGE{ shouldn't be needed
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {return false;}
    }*/;

    public abstract boolean requiresChoice(Player player, Component target, Orientation orientation);
}