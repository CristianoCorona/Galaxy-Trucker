package it.polimi.ingsw.app.server.model.player;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Optional;

public class Player {

    private final Rocket myRocket;
    private final Color color;
    private final Ship ship;
    private int position;
    public String nickname;
    private Component currPick;
    private int destroyedComponents;
    private int credits;
    private boolean shipReadyOrSafe;
    private boolean validShip;
    public Optional<PrepDeck> scryDeck;
    public boolean fullHand;
    public boolean choiceNeeded;
    private int basicCannonPower;
    private int basicEnginePower;


    public Player(Rocket myRocket, Color color, Ship ship, int position, String nickname) {
        this.myRocket = myRocket;
        this.color = color;
        this.ship = ship;
        this.position = position;
        this.nickname = nickname;

        // Initial values
        this.destroyedComponents = 0;
        this.credits = 0;
        this.validShip = false;
        this.shipReadyOrSafe = false;
        this.scryDeck = Optional.empty();
        this.fullHand = false;
        this.choiceNeeded = false;
    }

    public void setCurrPick(Component currPick) throws FullHandsExc{
        if(this.fullHand){
            throw new FullHandsExc("Hands are already full, you can't pick more components");
        }
        this.currPick = currPick;
        fullHand = true;
    }

    public void setScryDeck(PrepDeck scryDeck){
        this.scryDeck = Optional.ofNullable(scryDeck);
    }

    public Optional<PrepDeck> getScryDeck(){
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

    public void addToComponent(int type, int row, int col) throws InvalidComponentExc, EmptyExc, OutOfBoundsExc {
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

        try {
            component.setPrimaryInfo(type);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Invalid type index");
        }
        catch (NoMoreSpaceExc e) {
            System.out.println(e.getMessage());
        }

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
            case CANNON_STRENGTH:
                this.basicCannonPower = total;
                break;
            case ENGINE_STRENGTH:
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
                    this.basicCannonPower += 2;
                }
            }
        }


        return total;
    }

    public void weldComponent(int row, int col){
        try {
            if (currPick == null) {
                throw new IllegalStateException("No component selected");
            }
            ship.weldComponent(currPick, row, col);
            fullHand = false;
        }
        catch (InvalidSpaceExc e) {
            System.out.println(e.getMessage());
        }

    }

    public void destroyComponent(int row, int col){
        try{
            ship.destroyComponent(row, col);
            destroyedComponents++;
        }
        catch(OutOfBoundsExc | EmptyExc e) {
            System.out.println(e.getMessage());
        }
    }

    public Optional<Component> getComponent(int row, int col){
        try {
            return ship.getFromGrid(row, col);
        }
        catch(OutOfBoundsExc e) {
            System.out.println(e.getMessage());
            return Optional.empty();
        }
    }

    public void sellGoods(){
        HashMap<String, ArrayList<Component>> componentsMap = ship.getComponents_map();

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

    public void improveCriterion(int row_battery, int col_battery){
    } //TODO

    public boolean isLapped(){} //TODO

}


