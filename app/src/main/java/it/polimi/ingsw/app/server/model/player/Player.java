package it.polimi.ingsw.app.server.model.player;

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.*;

import java.util.*;
import java.util.stream.Collectors;

public class Player {

    private final Rocket rocket;
    private final PlayerColor playerColor;
    private Ship ship;
    private int position;
    private final String nickname;
    private Component currentPick;
    private int destroyedComponents;
    private int credits;
    private boolean shipReady;
    private boolean shipSafe;
    private boolean validShip;
    private Optional<ArrayList<Card>> scryDeck;
    private int deck_index;
    private boolean handFull;
    private boolean choiceNeeded;
    private int cannonPower=0;
    private int enginePower=0;
    private int crewmatesNumber=0;
    private Set<Component> usedForImprovement = new HashSet<>();

    public Player(PlayerColor color, String nickname, boolean[][] constraints) {

        this.playerColor = color;
        this.nickname = nickname;

        this.destroyedComponents = 0;
        this.credits = 0;
        this.validShip = false;
        this.shipReady = false;
        this.shipSafe = true;
        this.scryDeck = Optional.empty();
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

    public void setCurrentPick(Component currentPick) throws HandFullExc, AlreadyFinishedExc{
        if(this.handFull)
            throw new HandFullExc();
        this.currentPick = currentPick;
        handFull = true;
    }

    public Component getCurrentPick() {
        return currentPick;
    }

    public void setScryDeck(ArrayList<Card> scryDeck){
        this.scryDeck = Optional.ofNullable(scryDeck);
    }

    public void setDeckIndex(int index){
        this.deck_index = index;
    }

    public int getDeckIndex(){
        return this.deck_index;
    }

    public Optional<ArrayList<Card>> getScryDeck(){
        return scryDeck;
    }

    public void setShipReady(boolean shipReady) {
        this.shipReady = shipReady;
    }

    public boolean getShipReady() {return this.shipReady;}

    public boolean getShipSafe() {return this.shipSafe;}

    public void setShipSafe(boolean shipSafe) { this.shipSafe = shipSafe;}

    public boolean isShipEquipped() { //da usare in PreparingFlight
        ArrayList<Component> cabins = ship.getComponents_map().getOrDefault("Cabin", new ArrayList<>());
        shipReady = true;

        for (Component c : cabins) {
            if (c.getPrimaryInfo() == 0) {
                shipReady = false;
                break;
            }
        }
        return shipReady;
    }

    public void checkShip() {
        boolean hasValidConnections = ship.checkConnections();
        boolean hasNoIslands = ship.checkIslands();

        validShip = hasValidConnections && hasNoIslands;
    }

    public boolean isValidShip(){
        checkShip();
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
        if(GoodsType.values()[type] == GoodsType.RED && !componentCode.equals("SpecialCargoHold"))
            throw new InvalidComponentExc("This cargo hold can't hold red goods");
        if(component.getCargoArray().stream().allMatch(Optional::isPresent)) //if every optional contains a value, then the cargo is already full
            throw new NoMoreSpaceExc();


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

        ArrayList<Component> cabins = componentsMap.getOrDefault("Cabin", new ArrayList<>());
        int alienBonus = 0;

        // Power added by aliens
        if (total > 0) {
            for (Component c : cabins) {
                Type type = c.getType();

                if (type == Type.ORANGE_ALIEN && criterion == CriterionType.ENGINE_POWER) {
                    alienBonus += 2;
                }
                else if (type == Type.PURPLE_ALIEN && criterion == CriterionType.CANNON_POWER) {
                    alienBonus += 20;
                }
            }
        }

        switch (criterion) {
            case CANNON_POWER:
                this.cannonPower = total + alienBonus;
                total = this.cannonPower; //the updated return value for computeCriterion()
                if(ship.getComponents_map().containsKey("DoubleCannon")) {
                    if(!ship.getComponents_map().get("DoubleCannon").isEmpty() && hasBatteries()){
                        choiceNeeded = true;
                    }
                }
                break;
            case ENGINE_POWER:
                this.enginePower = total + alienBonus;
                total = this.enginePower;
                if(ship.getComponents_map().containsKey("DoubleEngine")) {
                    if(!ship.getComponents_map().get("DoubleEngine").isEmpty() && hasBatteries()){
                        choiceNeeded = true;
                    }
                }
                break;
            case CREW_NUMBER:
                this.crewmatesNumber = total;
                break;
        }
        return total;
    }

    public void weldComponent(int row, int col) throws InvalidSpaceExc, HandEmptyExc, WrongItemExc{
        if (!handFull)
            throw new HandEmptyExc();
        if (currentPick == null)
            throw new WrongItemExc(); //player is looking at a scryDeck

        ship.weldComponent(currentPick, row, col);

        currentPick = null;
        handFull = false;
    }

    public void toSideBoard(Component component) throws HandEmptyExc, NoMoreSpaceExc, WrongItemExc{
        if (!handFull)
            throw new HandEmptyExc();
        if (currentPick == null)
            throw new WrongItemExc();

        ship.componentToSideboard(currentPick);

        currentPick = null;
        handFull = false;
    }

    public void fromSideboard(int index) throws HandFullExc, EmptyExc, AlreadyFinishedExc{
        if (handFull)
            throw new HandFullExc();

        currentPick = ship.componentFromSideboard(index);
        handFull = true;

    }

    public void destroyComponent(int row, int col) throws InvalidSpaceExc{
        ship.destroyComponent(row, col);
        destroyedComponents++;
        computeCriterion(CriterionType.CREW_NUMBER);
    }

    public Optional<Component> getComponent(int row, int col) throws OutOfBoundsExc{
            return ship.getFromGrid(row, col);
    }
    //this method returns the credits earned from selling goods, but it doesn't set add them to the field!
    public int sellGoods(){
        int credits = 0;

        credits+=sellGoods("CargoHold");
        credits+=sellGoods("SpecialCargoHold");
        return credits;
    }
    //Auxiliar method
    private int sellGoods(String cargoHoldType){
        int credits = 0;
        HashMap<String, ArrayList<Component>> componentsMap = ship.getComponents_map();
        ArrayList<Component> cargoHolds = componentsMap.get(cargoHoldType);
        if(cargoHolds == null) return 0; //in case there is no CargoHold or SpecialCargoHold (or neither)

        for(Component c : cargoHolds) {
            credits += c.getPrimaryInfo();
            //actual cleaning of cargoHold
            ArrayList<Optional<GoodsType>> cargoArray = c.getCargoArray();
            for (int i = 0; i < cargoArray.size(); i++) {
                if (cargoArray.get(i).isPresent()) {
                    try {
                        c.removeUnit(i);
                    } catch (NoMoreToRemoveExc e) {
                        //trying to remove something not present; not a fatal error
                    }
                }
            }
        }
            return credits;
    }

    public boolean getChoiceNeeded() {
        return choiceNeeded;
    }

    public int getPosition() {
        return position;
    }

    public int getCannonPower() {
        return cannonPower;
    }

    public int getEnginePower() {
        return enginePower;
    }

    public int getCrewmatesNumber() {
        return crewmatesNumber;
    }

    public Ship getShip() {
        return ship;
    }

    public Set<Component> getUsedForImprovement() {
        return usedForImprovement;
    }

    public void resetUsedForImprovement() {
        usedForImprovement.clear();
    }

    public void improveCriterion(CriterionType criterion, int row_improve, int col_improve, int row_battery, int col_battery) throws NoMoreToRemoveExc { //TODO deve settare il booleano choiceNeeded se il criterio non è più migliorabile
        Optional<Component> batteryComponent = ship.getFromGrid(row_battery, col_battery);
        if(batteryComponent.isEmpty()) {
            throw new EmptyExc();
        }
        if(!batteryComponent.get().getComponentCode().equals("BatteryComponent")){
            throw new InvalidComponentExc("Not a valid battery component");
        }
        int numBatteries = batteryComponent.get().getPrimaryInfo();
        Optional<Component> activatedComponent = ship.getFromGrid(row_improve, col_improve);
        if (activatedComponent.isEmpty()) {
            throw new EmptyExc();
        }
        if(numBatteries==0){
            throw new InvalidComponentExc("Not enough batteries in this BatteryComponent");
        }

        switch(criterion){
            case ENGINE_POWER -> {
                if(!activatedComponent.get().getComponentCode().equals("DoubleEngine")){
                    throw new InvalidComponentExc("You should use a DoubleEngine!");
                }
                if(usedForImprovement.contains(activatedComponent.get())){
                    throw new InvalidComponentExc("You already used this DoubleEngine in this round");
                }
                usedForImprovement.add(activatedComponent.get());
                batteryComponent.get().removeUnit(1);
                enginePower += activatedComponent.get().getPrimaryInfo();
                if(usedForImprovement.containsAll(new HashSet<>(ship.getComponents_map().get("DoubleEngine"))) || !hasBatteries()){ //if there's no battery left or he used every doubleComponent in his ship no choice is required anymore
                    choiceNeeded = false;
                    resetUsedForImprovement();
                }
            }
            case CANNON_POWER -> {
                if(!activatedComponent.get().getComponentCode().equals("DoubleCannon")){
                    throw new InvalidComponentExc("You should use a DoubleCannon!");
                }
                if(usedForImprovement.contains(activatedComponent.get())){
                    throw new InvalidComponentExc("You already used this DoubleCannon in this round");
                }
                usedForImprovement.add(activatedComponent.get());
                batteryComponent.get().removeUnit(1);
                cannonPower += activatedComponent.get().getPrimaryInfo();
                if(usedForImprovement.containsAll(new HashSet<>(ship.getComponents_map().get("DoubleCannon"))) || !hasBatteries()){
                    choiceNeeded = false;
                    resetUsedForImprovement();
                }
            }
            default -> { throw new RuntimeException("Nothing to improve");}
        }
    }

    public int getValueFromCriterion(CriterionType criterionType){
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
            default -> {
                throw new RuntimeException("Invalid criterion type");
            }
        }
    }

    public boolean isLapped(int numOfPlayers){
        return position > numOfPlayers;
    }

    public int getDestroyedComponents() {
        return destroyedComponents;
    }

    public void setDestroyedComponents(int setted) { destroyedComponents=setted;}

    public String getNickname() {
        return nickname;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public void addCredits(int value){
        this.credits += value;
    }

    public void removeCredits(int toremove){
        this.credits -= toremove;
        if(this.credits < 0)
            this.credits = 0;
    }

    public void payPenalty(){
        removeCredits(destroyedComponents);
        destroyedComponents = 0;
    }

    public int countExposedConnectors() {
        return ship.countExposedConnectors();
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public void addCrewmate(int row, int col, int type) throws NoMoreSpaceExc, OutOfBoundsExc, InvalidComponentExc, AlreadyFinishedExc, IllegalArgumentException{

        if (type > 2 || type < 0)
            throw new IllegalArgumentException("Invalid crewmate type");

        if (row == 2 && col == 3) {
            if (Type.values()[type] != Type.HUMAN) {
                throw new InvalidComponentExc("Starting cabin (2,3) can only contain humans!");
            }
        }

        if (isShipEquipped())
            throw new AlreadyFinishedExc();

        Optional<Component> emptyCabin;
        emptyCabin = ship.getFromGrid(row, col);

        if (emptyCabin.isEmpty() || !emptyCabin.get().getComponentCode().equals("Cabin"))
            throw new InvalidComponentExc("Component is empty or not a cabin");
        if(emptyCabin.get().getPrimaryInfo() > 0)
            throw new NoMoreSpaceExc();

        Type crewmateType = Type.values()[type];
        if(crewmateType == Type.HUMAN){
            emptyCabin.get().setPrimaryInfo(type);
        } else {
            if((crewmateType == Type.PURPLE_ALIEN && hasAlien(Type.PURPLE_ALIEN)) ||
                    (crewmateType == Type.ORANGE_ALIEN && hasAlien(Type.ORANGE_ALIEN))) {
                throw new AlienLimitReachedExc();  //each ship can contain max 1 alien per color
            }

            //if crewmate type is alien, this searches for adjacent compatible LifeSupportSystem
            boolean foundSupport = false;

            for (Orientation orientation : Orientation.values()) {
                Optional<Component> neighbour = emptyCabin.get().getNeighbor(ship, orientation);

                if (neighbour.isPresent() && neighbour.get().getComponentCode().equals("LifeSupportSystem")) {
                    LifeSupportSystem support = (LifeSupportSystem) neighbour.get();

                    if(support.getType() == crewmateType){
                        foundSupport = true;
                        break;
                    }
                }
            }
            if(!foundSupport) {
                throw new InvalidSpaceExc("This alien cannot survive here! There's no life support!");
            }
            emptyCabin.get().setPrimaryInfo(type);
        }
    }

    //Auxiliar method: searches if there is already a specific color alien (each ship can only contain 1 type of alien)
    private boolean hasAlien(Type targetType) {
        ArrayList<Component> cabins = ship.getComponents_map().getOrDefault("Cabin", new ArrayList<>());

        for(Component c : cabins) {
            if(c.getType() == targetType) {
                return true;
            }
        }
        return false;
    }

    public void emptySideBoard(){
        for (int i = 0; i <= 1 ; i++) {
            try {
                ship.componentFromSideboard(i);
                destroyedComponents++;
            } 
            catch (EmptyExc e) {}
        }
    }

    public void emptyShip(){ // deallocate the ship, leave to GC the trash eater, destroyer of worlds <^___^>
        ship = null;
    }

    public void removeFromComponent(int row, int col, int toRemove) throws NoMoreToRemoveExc {
        Optional<Component> component = ship.getFromGrid(row, col);
        if(component.isEmpty())
            throw new EmptyExc();
        if(component.get().getComponentCode().equals("CargoHold")||component.get().getComponentCode().equals("SpecialCargoHold")){
            component.get().removeUnit(toRemove);
            return;
        }
        if((component.get().getPrimaryInfo() == 0 || component.get().getPrimaryInfo() < toRemove))
            throw new NoMoreToRemoveExc();

        component.get().removeUnit(toRemove); //int toRemove is the index of the removed cargo in case the component is a CargoHold

        if(component.get().getComponentCode().equals("Cabin"))
            computeCriterion(CriterionType.CREW_NUMBER); //updates crewmatesNumber
    }

    public boolean hasBatteries(){
        if(!ship.getComponents_map().containsKey("BatteryComponent")) //if there's no BatteryComponent return false
            return false;
        for(Component c : ship.getComponents_map().get("BatteryComponent"))
            if(c.getPrimaryInfo()!=0) //if at least one cabin contains a battery, return true
                return true;
        return false;
    }

}
