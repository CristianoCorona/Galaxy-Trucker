package it.polimi.ingsw.app.server.model.player;

//import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Optional;

public class Player {

    private final Rocket rocket;
    private final PlayerColor playerColor;
    private Ship ship;
    private int position;
    private String nickname;
    private Component currentPick;
    private int destroyedComponents;
    private int credits;
    private boolean shipReadyOrSafe;
    private boolean validShip;
   // private Optional<ArrayList<Card>> scryDeck;
    private boolean handFull;
    private boolean choiceNeeded;
    private int basicCannonPower;
    private int basicEnginePower;
    private int crewmatesNumber;

    private int improvedCannonPower;
    private int improvedEnginePower;


    public Player(PlayerColor color, String nickname, boolean[][] constraints) {

        this.playerColor = color;
        this.nickname = nickname;

        this.destroyedComponents = 0;
        this.credits = 0;
        this.validShip = false;
        this.shipReadyOrSafe = false;
     //   this.scryDeck = Optional.empty();
        this.handFull = false;
        this.choiceNeeded = false;

        this.ship = new Ship(constraints);
        this.rocket = new Rocket(this, color);
    }


    public boolean getFullHand(){
        return handFull;
    }

    public void setFullHand(boolean full){
        this.handFull = full;
    }

    public int getCredits(){
        return credits;
    }

    public void setCurrentPick(Component currentPick) throws HandFullExc{
        if(this.handFull){
            throw new HandFullExc();
        }
        this.currentPick = currentPick;
        handFull = true;
    }

    public Component getCurrentPick() {
        return currentPick;
    }

 /*   public void setScryDeck(ArrayList<Card> scryDeck){
        this.scryDeck = Optional.ofNullable(scryDeck);
    }

    public Optional<ArrayList<Card>> getScryDeck(){
        return scryDeck;
    }*/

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

    public void setChoiceNeeded(boolean choiceNeeded) {
        this.choiceNeeded = choiceNeeded;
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

/*
    public int computeCriterion(CriterionType criterion) {
        HashMap<String, ArrayList<Component>> componentsMap = ship.getComponents_map();
        ArrayList<Component> components = componentsMap.getOrDefault(criterion.getComponentKey(), new ArrayList<>());

        int total = 0;
        for (Component component : components) {
            if(criterion == CriterionType.CREW_NUMBER && component.getType() == Type.HUMAN) { //Counts only (human) crewmates
                total += component.getPrimaryInfo();
            } else {
                //For the other criterions (cannonPower, enginePower)
                total += component.getPrimaryInfo();
            }
        }

        switch (criterion) {
            case CANNON_POWER:
                this.basicCannonPower = total;
                break;
            case ENGINE_POWER:
                this.basicEnginePower = total;
                break;
            case CREW_NUMBER:
                this.crewmatesNumber = total;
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
*/

    public void weldComponent(int row, int col) throws InvalidSpaceExc, EmptyHandsExc{
            if (currentPick == null) {
                throw new EmptyHandsExc("EmptyHands");
            }
            ship.weldComponent(currentPick, row, col);
            currentPick = null;
            handFull = false;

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

    public int getCrewmatesNumber() {
        return crewmatesNumber;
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

    //TODO: dato che ho tolto l'attributo statico numOfPlayers, dovrò sfruttare qualcos'altro (forse posso aggiungere un attributo Game da cui sfrutto il size degli active_players?)
    public boolean isLapped(int numOfPlayers){
        return position > numOfPlayers;
    }

    public int getDestroyedComponents() {
        return destroyedComponents;
    }


    public String getNickname() {
        return nickname;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public void addCredits(int value){
        this.credits += value;
    }

    public void payPenalty() {
        for(int i = 0; i < destroyedComponents && credits > 0; i++) {
            credits--;
        }
    }

    public int countExposedConnectors() {
        return ship.countExposedConnectors();
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public void addCrewmate(int row, int col, int type) throws NoMoreSpaceExc {
        Optional<Component> emptyCabin = ship.getFromGrid(row, col);
        emptyCabin.get().setPrimaryInfo(type);

    }


    /*
    //TODO CRITICO! da rivedere perchè potrei mettere il riferimento della Ship a null e sfruttare il garbage collector
       solo se non ci fosse nient'altro che fa riferimento alla ship, probabilmente dovrò implementare un metodo di cleanUp() che
       svuota tutto manualmente.
    public void emptyShip() {
        this.ship = null;
    }
     */


}




