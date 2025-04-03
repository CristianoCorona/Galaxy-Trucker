package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Optional;

public enum Choice {
    BATTERY_CHOICE{
        @Override
        public void handle(Game game,Player player, boolean choice, int row, int col, int num) {
            if(choice){
                Optional<Component> batteryComponent = player.getShip().getFromGrid(row,col);
                if(batteryComponent.isPresent() && batteryComponent.get().getComponentCode().equals("BatteryComponent")){
                    player.useBattery(row,col);
                }
                else{
                    throw(new InvalidComponentExc("Not a BatteryComponent"));
                }
            }
        }
    },
    CREW_CHOICE{
        @Override
        public void handle(Game game,Player player, boolean choice, int row, int col, int num) {
            if(choice){
                Optional<Component> cabin = player.getShip().getFromGrid(row,col);
                if(cabin.isPresent() && cabin.get().getComponentCode().equals("Cabin")){
                    player.killCrewmate(row,col);
                }
                else{
                    throw(new InvalidComponentExc("Not a CargoHold"));
                }
            }
        }
    },
    GOODS_CHOICE{
        @Override
        public void handle(Game game,Player player, boolean choice, int row, int col, int num) {
            Optional<Component> cargoHold = player.getShip().getFromGrid(row,col);
            if(cargoHold.isPresent() && (cargoHold.get().getComponentCode().equals("CargoHold")||cargoHold.get().getComponentCode().equals("SpecialCargoHold"))){
                choice?player.addGood(row,col,num):player.removeGood(row,col,num);
            }
        }
    },
    LANDINGPLANET_CHOICE{
      @Override
      public void handle(Game game, Player player, boolean choice, int row, int col, int num) {
          if(choice){
            try{
                Planet targetPlanet = game.getContext().getAvailablePlanets().get(num);
            }
            catch(IndexOutOfBoundsException e){throw e;}
            try{
                targetPlanet.setPlayer(player.getPlayerColor());
            }
            catch(InvalidSpaceExc e){throw e;}
          }

      }
    };

    public abstract void handle (Game game,Player player, boolean choice, int row, int col, int num);

}
