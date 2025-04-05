package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.exceptions.NoMoreToRemoveExc;
import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public enum Choice {
    BATTERY_CHOICE{
        @Override
        public void visit(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
            game.getContext().getCurrentCard().handleBatteryChoice(game, player, choice, row_battery, col_battery,  row_target,  col_target, num);
        }

        @Override
        public void handle(Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num) {
            if(choice){
                Optional<Component> batteryComponent = player.getShip().getFromGrid(row_battery,col_battery);
                if(batteryComponent.isPresent() && batteryComponent.get().getComponentCode().equals("BatteryComponent")){
                    player.useBattery(row_battery,col_battery);
                }
                else{
                    throw(new InvalidComponentExc("Not a BatteryComponent"));
                }
            }
        }

        @Override
        public boolean canStillDecide(Player player, List<Component> usedComponents) {
            int numBatteries = player.getShip().getComponents_map().get("BatteryComponent").stream()
                    .map(c->c.getPrimaryInfo())
                    .reduce(0,Integer::sum);
            if(numBatteries <= 0){
                return false;
            }
            if(usedComponents.isEmpty()){ //assumption; if you get here is because you had at least one choice; if you didn't use any component you can still choose!
                return true;
            }
            List<Component> totalComponents = player.getShip().getComponents_map().get(usedComponents.getFirst().getType());
            return !(new HashSet<>(totalComponents).equals(new HashSet<>(usedComponents))); //then he can still choose
        }
    },
    CREW_CHOICE{

        @Override
        public void visit(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
            game.getContext().getCurrentCard().handleCrewChoice(game, player, choice, row_battery, col_battery,  row_target,  col_target, num);
        }

        @Override
        public void handle(Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num) {
            if(choice){
                Optional<Component> cabin = player.getShip().getFromGrid(row_target,col_target);
                if(cabin.isPresent() && cabin.get().getComponentCode().equals("Cabin")){
                        player.killCrewmates(row_target,col_target,num); //todo: this method should handle the NoMoreToRemove exception
                }
                else{
                    throw(new InvalidComponentExc("Not a CargoHold"));
                }
            }
        }

        @Override
        public boolean canStillDecide(Player player, List<Component> usedComponents) {
            int numCrewmates = player.getShip().getComponents_map().get("Cabin").stream()
                    .map(c->c.getPrimaryInfo())
                    .reduce(0,Integer::sum);
            return numCrewmates>0;
        }
        
    },
    GOODS_CHOICE{

        @Override
        public void visit(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
            game.getContext().getCurrentCard().handleGoodsChoice(game, player, choice, row_battery, col_battery,  row_target,  col_target, num);
        }

        @Override
        public void handle(Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num) {
            Optional<Component> cargoHold = player.getShip().getFromGrid(row_target,col_target);
            if(cargoHold.isPresent() && (cargoHold.get().getComponentCode().equals("CargoHold")||cargoHold.get().getComponentCode().equals("SpecialCargoHold"))){
                if(choice)
                    player.addGood(row_target,col_target,num);
                else
                    player.removeGood(row_target,col_target,num);
            }
        }

        @Override
        public boolean canStillDecide(Player player, List<Component> usedComponents) {
            //todo: when are you forced to stop deciding for goods? Does it really matter?
            return true;
        }
    },
    LANDINGPLANET_CHOICE{

        @Override
        public void visit(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
            game.getContext().getCurrentCard().handleLandingPlanetChoice(game, player, choice, row_battery, col_battery,  row_target,  col_target, num);
        }

      @Override
      public void handle(Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num) {
          if(choice){
            try{
                Planet targetPlanet = game.getContext().getAvailablePlanets().get(num);
                targetPlanet.setPlayer(player.getPlayerColor());
            }
            catch(IndexOutOfBoundsException e){throw e;}
            catch(InvalidSpaceExc e){throw e;}
          }

      }
    },
    YESORNO_CHOICE{
        @Override
        public void visit(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
            game.getContext().getCurrentCard().handleYesOrNoChoice(game, player, choice, row_battery, col_battery,  row_target,  col_target, num);
        }

        @Override
        public void handle(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        }
    };

    public abstract void visit(Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num);
    public abstract void handle (Game game, Player player, boolean choice, int row_battery, int col_battery,int row_target, int col_target, int num);
    public boolean canStillDecide(Player player,List<Component> usedComponents){return true;}
}
