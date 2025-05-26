package it.polimi.ingsw.app.CLI_CLIENT.player;

import it.polimi.ingsw.app.CLI_CLIENT.component.Component;

import java.util.Optional;

public class Player  {



    private final PlayerColor playerColor;
    private final String nickname;
    private final Rocket rocket;
    private int position;
    private int credits;
    private int destroyedComponents;
    private Ship ship;
    private boolean shipReadyOrSafe;


    private Component currentPick;
    private boolean handFull;


    public Player(PlayerColor color, String nickname, boolean[][] constraints) {

        this.playerColor = color;
        this.nickname = nickname;

        this.position = 0;
        this.credits = 0;
        this.destroyedComponents = 0;
        this.rocket = new Rocket(this, color);
        this.ship = new Ship(constraints);
        this.shipReadyOrSafe = false;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public int getCredits() {
        return credits;
    }

    public int getPosition() {
        return position;
    }

    public String getNickname() {
        return nickname;
    }

    public PlayerColor getColor() {
        return playerColor;
    }

    /// component
    public int getDestroyedComponents() {
        return destroyedComponents;
    }

    //called when server notifies component losses
    public void setDestroyedComponents(int destroyedComponents) {
        this.destroyedComponents = destroyedComponents;
    }

    //no logic, update the player's position, called when the server notifies a position change
    public void setPosition(int position) {
        this.position = position;
    }

    //called when the server notifies a credit change
    public void addCredits(int credits) {
        this.credits += credits;
    }

    public void setCurrentPick(Component currentPick) {
        this.currentPick = currentPick;
        handFull = true;
    }

    public Component getCurrentPick() {
        return currentPick;
    }

    /// crewmates
    public void addCrewmate(int row, int col, int type) {
        Optional<Component> emptyCabin;
        emptyCabin = ship.getFromGrid(row, col);
        emptyCabin.get().setPrimaryInfo(type);
    }

    public void emptyShip() {
        ship = null;
    }

    public void setShipReady(boolean shipReadyOrSafe) {
        this.shipReadyOrSafe = shipReadyOrSafe;
    }

    public void payPenalty(){
        removeCredits(destroyedComponents);
        destroyedComponents = 0;
    }
    public void removeCredits(int toremove){
        this.credits -= toremove;
        if(this.credits < 0)
            this.credits = 0;
    }

    public void destroyComponent(int row, int col)  {
        ship.setComponent(row,col,Optional.empty());
        destroyedComponents++;
    }

    public Ship getShip() {
        return ship;
    }
    public void weldComponent(int row , int col){
        ship.setComponent(col,row,Optional.of(currentPick));
    }

    public void setFullHand(boolean handFull) {
        this.handFull = handFull;
    }

    public void toSideBoard(Component component){
        ship.componentToSideboard(currentPick);
    }

    public void fromSideBoard(int index){
        currentPick=ship.componentFromSideboard(index);
    }



}


