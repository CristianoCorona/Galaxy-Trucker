package it.polimi.ingsw.app.server.model.components;

import it.polimi.ingsw.app.server.model.player.Ship;

import java.util.Optional;

public enum Orientation{
    NORTH{
        @Override
        public Optional<Component> getHitComponent(Ship ship, int dices_result){
            Optional<Component> target = Optional.empty();
            int scaled_dices = dices_result - ship.getFirstColIndex(); //we scale the result with the col offset of the cardboard
            if(ship.outOfBounds(0,scaled_dices)) //if the column is not valid
                return target; //return empty Optional
            for (int row=0;row<ship.getGridColLength();row++){ //scrolling through the column defined by dices
                if(ship.getFromGrid(row,scaled_dices).isPresent()) //I return the first Component I find
                    return ship.getFromGrid(row,scaled_dices);
            }
            return target; //if I get here I found no Component and player is safe
        }
    }, WEST{
        @Override
        public Optional<Component> getHitComponent(Ship ship, int dices_result){
            Optional<Component> target = Optional.empty();
            int scaled_dices = dices_result - ship.getFirstRowIndex(); //we scale the result with the row offset of the cardboard
            if(ship.outOfBounds(scaled_dices,0)) //if the row is not valid
                return target; //return empty Optional
            for (int col=0;col<ship.getGridRowLength();col++){ //scrolling through the row defined by dices
                if(ship.getFromGrid(scaled_dices,col).isPresent()) //I return the first Component I find
                    return ship.getFromGrid(scaled_dices,col);
            }
            return target; //if I get here I found no Component and player is safe
        }
    }, SOUTH{
        @Override
        public Optional<Component> getHitComponent(Ship ship, int dices_result){
            Optional<Component> target = Optional.empty();
            int scaled_dices = dices_result - ship.getFirstColIndex(); //we scale the result with the col offset of the cardboard
            if(ship.outOfBounds(0,scaled_dices)) //if the column is not valid
                return target; //return empty Optional
            for (int row=ship.getGridColLength()-1;row>=0;row--){ //scrolling (backwards!) through the column defined by dices
                if(ship.getFromGrid(row,scaled_dices).isPresent()) //I return the first Component I find
                    return ship.getFromGrid(row,scaled_dices);
            }
            return target; //if I get here I found no Component and player is safe
        }
    }, EAST{
        @Override
        public Optional<Component> getHitComponent(Ship ship, int dices_result){
            Optional<Component> target = Optional.empty();
            int scaled_dices = dices_result - ship.getFirstRowIndex(); //we scale the result with the row offset of the cardboard
            if(ship.outOfBounds(scaled_dices,0)) //if the row is not valid
                return target; //return empty Optional
            for (int col= ship.getGridColLength()-1;col>=0;col--){ //scrolling (backwards!) through the row defined by dices
                if(ship.getFromGrid(scaled_dices,col).isPresent()) //I return the first Component I find
                    return ship.getFromGrid(scaled_dices,col);
            }
            return target; //if I get here I found no Component and player is safe
        }
    };

    //this method computes whether given a ship and an integer there's a component hit scrolling through the section defined by the int and the Orientation
    public abstract Optional<Component> getHitComponent(Ship ship, int dices_result);

    public Orientation rightRotate(){
        Orientation[] directions = values();
        return directions[(this.ordinal() + 3) % directions.length];
    }

    public Orientation leftRotate(){
        Orientation[] directions = values();
        return directions[(this.ordinal() + 1) % directions.length];
    }
}
