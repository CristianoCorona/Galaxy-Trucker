package it.polimi.ingsw.app.client.LightModel.player;

import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.card.LightCriterionType;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.cards.CriterionType;
import it.polimi.ingsw.app.server.model.player.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LightPlayer {



    private final PlayerColor playerColor;
    private final String nickname;
    private final LightRocket rocket;
    private int position;
    private int credits;
    private int destroyedComponents;
    private LightShip ship;
    private boolean shipReady = false;
    private boolean shipSafe = true;
    private boolean validShip = true;

    private List<LightCard> scryDeck;


    private LightComponent currentPick;
    private boolean handFull;

    private int enginePower;
    private int cannonPower;
    private int crewmatesNumber;
    private int exposedConnectors;


    public LightPlayer(PlayerColor color, String nickname, boolean[][] constraints) {

        this.playerColor = color;
        this.nickname = nickname;

        this.position = 0;
        this.credits = 0;
        this.destroyedComponents = 0;
        this.rocket = new LightRocket(this, color);
        this.ship = new LightShip(constraints);
    }

    public LightRocket getRocket() {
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

    /// decks

    public List<LightCard> getScryDeck() {return scryDeck;}

    public void setScryDeck(List<LightCard> scryDeck) { this.scryDeck = scryDeck;}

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
    public void setCredits(int credits) {
        this.credits = credits;
    }

    public void setCurrentPick(LightComponent currentPick) {
        this.currentPick = currentPick;
        handFull = true;
    }

    public LightComponent getCurrentPick() {
        return currentPick;
    }

    /// crewmates
    public void addCrewmate(int row, int col, int type) {
        Optional<LightComponent> emptyCabin;
        emptyCabin = ship.getFromGrid(row, col);
        emptyCabin.get().setPrimaryInfo(type);
    }

    public void emptyShip() {
        ship = null;
    }

    public void setShipReady(boolean shipReady) {
        this.shipReady = shipReady;
    }

    public boolean getShipReady() { return shipReady;}

    public void setShipSafe(boolean shipSafe) { this.shipSafe = shipSafe;}

    public boolean getShipSafe() { return this.shipSafe;}

    public void setValidShip(boolean validShip) { this.validShip = validShip;}

    public boolean getValidShip() { return this.validShip; }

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
        ship.destroyComponent(row,col);
        destroyedComponents++;
    }

    public LightShip getShip() {
        return ship;
    }
    public void weldComponent(int row , int col){
        ship.weldComponent(currentPick,row,col);
    }

    public void setFullHand(boolean handFull) {
        this.handFull = handFull;
    }

    public boolean getFullHand() { return handFull;}

    public void toSideBoard(LightComponent component, int index){
        ship.componentToSideboard(currentPick,index);
    }

    public void fromSideBoard(int index){
        currentPick=ship.componentFromSideboard(index);
    }

    public int getValueFromCriterion(LightCriterionType criterionType){
        switch(criterionType){
            case CREW_NUMBER -> {
                return crewmatesNumber;
            }
            case ENGINE_POWER -> {
                return enginePower;
            }
            case CANNON_POWER -> {
                return cannonPower;
            }
            case EXPOSED_CONNECTORS -> {
                return exposedConnectors;
            }
            default -> {
                throw new RuntimeException("Invalid criterion type");
            }
        }
    }

    public void setValueFromCriterion(LightCriterionType criterionType, int value){
        switch(criterionType){
            case CREW_NUMBER -> {
                crewmatesNumber = value;
            }
            case ENGINE_POWER -> {
                enginePower =  value;
            }
            case CANNON_POWER -> {
                cannonPower = value;
            }
            case EXPOSED_CONNECTORS -> {
                exposedConnectors = value;
            }
            default -> {
                throw new RuntimeException("Invalid criterion type");
            }
        }
    }


}


