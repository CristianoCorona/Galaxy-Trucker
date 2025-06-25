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
    SMALL_METEOR("small meteor"){
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            if(target.isSmoothSide(orientation)){
                player.setShipSafe(true);
                player.setChoiceNeeded(false);
                return false;
            }
            return HitType.SMALL_CANNON.requiresChoice(player,target,orientation); //same logic
        }
    }, LARGE_METEOR ("large meteor"){
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            ArrayList<Component> cannons;

            if(player.getShip().getComponents_map().containsKey("Cannon")){
                cannons = player.getShip().getComponents_map().get("Cannon");
                for(Component cannon : cannons){ //if the list is present it's not empty because of destroyComponent logic in Ship
                    if(cannon.getOrientation().equals(orientation)) {
                        player.setShipSafe(true);
                        player.setChoiceNeeded(false);
                        return false;
                    }
                }
            }
            else if(player.getShip().getComponents_map().containsKey("DoubleCannon")) {
                boolean shootable = false;
                cannons = player.getShip().getComponents_map().get("DoubleCannon");
                for (Component doubleCannon : cannons) {
                    if (doubleCannon.getOrientation().equals(orientation)) {
                        shootable = true;
                        break;
                    }
                }
                if (shootable && player.hasBatteries()) {
                    player.setChoiceNeeded(true);
                    return true;
                }
            }
             //no useful cannon or DoubleCannon (or no batteries to use a doubleCannon)
            player.setShipSafe(false);
            player.setChoiceNeeded(false);
            return false;
        }

    }, SMALL_CANNON ("small cannon hit"){
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            boolean shielded = false;
            if(!player.getShip().getComponents_map().containsKey("ShieldGenerator")){
                player.setShipSafe(false);
                player.setChoiceNeeded(false);
                return false;
            }
            ArrayList<Component> shields = player.getShip().getComponents_map().get("ShieldGenerator");
            for (Component shield : shields) {
                if(shield.getOrientation().equals(orientation)){ //is there a shield well oriented?
                    shielded = true;
                    break;
                }
            }
            if(!shielded||(!player.hasBatteries())) {
                player.setShipSafe(false);
                player.setChoiceNeeded(false);
                return false;
            }
            player.setChoiceNeeded(true);//player has to decide if he wants to use his battery
            return true;
        }
    }, LARGE_CANNON ("large cannon hit"){
        @Override
        public boolean requiresChoice(Player player, Component target, Orientation orientation) {
            player.setShipSafe(false);
            player.setChoiceNeeded(false);
            return false;//the player is cooked
        }
    };
    private final String name;

    HitType(String name) { this.name = name;}

    public String getName() { return name; }

    public abstract boolean requiresChoice(Player player, Component target, Orientation orientation);
}