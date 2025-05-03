
package it.polimi.ingsw.app.server.model.player;

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Optional;

public class Player {

    private final Rocket myRocket;
    private final PlayerColor playerColor;
    private final Ship ship;
    private int position;
    private String nickname;
    private Component currPick;
    private int destroyedComponents;
    private int credits;
    private boolean shipReadyOrSafe;
    private boolean validShip;
    private Optional<PreparationDeck> scryDeck;
    private boolean fullHand;
    private boolean choiceNeeded;
    private int basicCannonPower;
    private int basicEnginePower;
    private static int numOfPlayers=0;

    private int improvedCannonPower;
    private int improvedEnginePower;


    public Player(Rocket myRocket, PlayerColor color, Ship ship, int position, String nickname) {

        numOfPlayers++;

        this.myRocket = myRocket;
        this.playerColor = color;
        this.ship = ship;
        this.position = position;
        this.nickname = nickname;

        this.destroyedComponents = 0;
        this.credits = 0;
        this.validShip = false;
        this.shipReadyOrSafe = false;
        this.scryDeck = Optional.empty();
        this.fullHand = false;
        this.choiceNeeded = false;
    }

    public boolean isHandFull(){
        return fullHand;
    }

    public boolean isChoiceNeeded(){
        return choiceNeeded;
    }

    public int getNumOfPlayers() {
        return numOfPlayers;
    }

    public int getCredits(){
        return credits;
    }

    public void setCurrPick(Component currPick) throws FullHandsExc{
        if(this.fullHand){
            throw new FullHandsExc();
        }
        this.currPick = currPick;
        fullHand = true;
    }

    public void setScryDeck(PreparationDeck scryDeck){
        this.scryDeck = Optional.ofNullable(scryDeck);
    }

    public Optional<PreparationDeck> getScryDeck(){
        return scryDeck;
    }

    public void setShipReady(boolean shipReadyOrSafe) {
        this.shipReadyOrSafe = shipReadyOrSafe;
    }

    public boolean isShipReady() {
        return shipReadyOrSafe;
    }

    public void checkShip() {
        boolean hasValidConnections = ship.checkConnections();
        boolean hasNoIslands = ship.checkIslands();

        validShip = hasValidConnections && hasNoIslands;
    }

    public boolean isValidShip(){
        return validShip;
    }


    public void addToComponent(int type, int row, int col) throws EmptyExc, OutOfBoundsExc, InvalidComponentExc, ArrayIndexOutOfBoundsException, NoMoreSpaceExc {
        Optional<Component> componentOptional = ship.getFromGrid(row, col);
        if (componentOptional.isEmpty()) {
            throw new EmptyExc();
        }

        if (ship.outOfBounds(row, col)){
            throw new OutOfBoundsExc();
        }

        Component component = componentOptional.get();
        String componentCode = component.getComponentCode();
        if (!componentCode.equals("CargoHold") && !componentCode.equals("SpecialCargoHold")) {
            throw new InvalidComponentExc("This component can't hold goods (" + row + ", " + col + ")");
        }

        component.setPrimaryInfo(type);

    }

    public int rollDices(){
        Random random = new Random();
        return (random.nextInt(6) + 1) + (random.nextInt(6) + 1);
    }

    public int computeCriterion(CriterionType criterion) {
        HashMap<String, ArrayList<Component>> componentsMap = ship.getComponents_map();

        ArrayList<Component> components = componentsMap.getOrDefault(criterion.getComponentKey(), new ArrayList<>());

        int total = 0;
        for (Component component : components) {
            total += component.getPrimaryInfo();
        }

        switch (criterion) {
            case CANNON_POWER:
                this.basicCannonPower = total;
                break;
            case ENGINE_POWER:
                this.basicEnginePower = total;
                break;
        }

        // Power added by aliens
        if (this.basicCannonPower > 0 || this.basicEnginePower > 0) {
            ArrayList<Component> cabins = componentsMap.getOrDefault("Cabin", new ArrayList<>());
            for (Component c : cabins) {
                Cabin cabin = (Cabin) c;
                Type type = cabin.getType();

                if (type == Type.ORANGE_ALIEN) {
                    this.basicEnginePower += 2;
                }
                else if (type == Type.PURPLE_ALIEN) {
                    this.basicCannonPower += 20;
                }
            }
        }


        return total;
    }

    public void weldComponent(int row, int col) throws InvalidSpaceExc, EmptyHandsExc{
            if (currPick == null) {
                throw new EmptyHandsExc();
            }
            ship.weldComponent(currPick, row, col);
            currPick = null;
            fullHand = false;

    }

    public void destroyComponent(int row, int col) throws OutOfBoundsExc, EmptyExc{
            ship.destroyComponent(row, col);
            destroyedComponents++;
    }

    public Optional<Component> getComponent(int row, int col) throws OutOfBoundsExc{
            return ship.getFromGrid(row, col);
    }

    public void sellGoods(){
        HashMap<String, ArrayList<Component>> componentsMap = ship.getComponents_map();
        credits = 0;

        ArrayList<Component> cargoHolds = componentsMap.get("CargoHold");
        for(Component c : cargoHolds){
            credits += c.getPrimaryInfo();
        }

        ArrayList<Component> specialCargoHolds = componentsMap.get("SpecialCargoHold");
        for(Component c : specialCargoHolds){
            credits += c.getPrimaryInfo();
        }
    }

    public void setChoiceNeeded(boolean choiceNeeded) {
        this.choiceNeeded = choiceNeeded;
    }

    public boolean getChoiceNeeded() {
        return choiceNeeded;
    }

    public int getPosition() {
        return position;
    }

    public int getBasicCannonPower() {
        return basicCannonPower;
    }

    public int getBasicEnginePower() {
        return basicEnginePower;
    }

    public Ship getShip() {
        return ship;
    }

    public void improveCriterion(int row_improve, int col_improve, int row_battery, int col_battery) throws NoMoreToRemoveExc {

        Optional<Component> batteryComponent = ship.getFromGrid(row_battery, col_battery);
        int numBatteries = batteryComponent.get().getPrimaryInfo();
        Optional<Component> activatedComponent = ship.getFromGrid(row_improve, col_improve);

        if (numBatteries != 0){
            batteryComponent.get().removeUnit(1);
            if(activatedComponent.get().getComponentCode() == "DoubleCannon"){
                improvedCannonPower = basicCannonPower + activatedComponent.get().getPrimaryInfo();
            }
            else if (activatedComponent.get().getComponentCode() == "DoubleEngine") {
                improvedEnginePower = basicEnginePower + activatedComponent.get().getPrimaryInfo();
            }

        }


    }

    public int getImprovedCannonPower() {
        return improvedCannonPower;
    }

    public int getImprovedEnginePower() {
        return improvedEnginePower;
    }

    public boolean isLapped(){
        return position > numOfPlayers;
    }

    public int getDestroyedComponents() {
        return destroyedComponents;
    }
}




