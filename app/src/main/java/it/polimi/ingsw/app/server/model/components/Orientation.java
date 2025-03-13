package it.polimi.ingsw.app.server.model.components;

public enum Orientation{
    NORTH, WEST, SOUTH, EAST;

    public Orientation rightRotate(){
        Orientation[] directions = values();
        return directions[(this.ordinal() + 1) % directions.length];
    }

    public Orientation leftRotate(){
        Orientation[] directions = values();
        return directions[Math.abs((this.ordinal() + 1) % directions.length)];
    }
}
