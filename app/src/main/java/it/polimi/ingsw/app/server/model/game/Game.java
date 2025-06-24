package it.polimi.ingsw.app.server.model.game;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.flightboard.*;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class Game{
    protected String type;
    protected State curr_state;
    private State prev_state;
    protected final Context context;
    protected HourGlass hourglass;
    protected final HashMap<PlayerColor, Player> starting_player;
    protected final ArrayList<Player> active_players;
    protected FlightBoard flightboard;
    protected final ArrayDeque<Component> secret_components;
    protected final ArrayList<Component> seen_components;

    public Game(){
        curr_state = State.SET_UP;
        context = new Context(this);
        starting_player = new HashMap<PlayerColor, Player>();
        active_players = new ArrayList<>();
        secret_components = new ArrayDeque<>();
        seen_components = new ArrayList<>();
    }

    /***COMMON***/
    protected void checkInputPlayer(PlayerColor color){ //auxiliary method for useful check in a lot of methods
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");
    }

    public HourGlass getHourglass() { return hourglass; }
    public void setState(State next_state){
        this.curr_state = next_state;
    }

    public void updatePreviousState(){
        if(curr_state != prev_state)
            prev_state = curr_state;
    }

    public void removeActivePlayer(String nickname) {
        boolean removed = active_players.removeIf(player -> player.getNickname().equals(nickname));
        if (!removed) {
            throw new IllegalArgumentException("Player '" + nickname + "' is not active or does not exist");
        }
    }

    public void restoreActivePlayer(String nickname) {
        // Checking if this player was a starter
        boolean isPresent = starting_player.values().stream()
                .anyMatch(p -> p.getNickname().equals(nickname));

        if (!isPresent) {
            throw new IllegalArgumentException("Player not in starting players");
        }

        // Checking if player is already active
        boolean isAlreadyActive = active_players.stream()
                .anyMatch(p -> p.getNickname().equals(nickname));

        if (isAlreadyActive) {
            throw new IllegalArgumentException("Player already active");
        }

        //adding player back to active_players
        Player playerToRestore = starting_player.values().stream()
                .filter(p -> p.getNickname().equals(nickname))
                .findFirst()
                .orElseThrow();

        active_players.add(playerToRestore);
    }
    
    public void orderActivePlayers(){
        active_players.sort(Comparator.comparingInt(Player::getPosition));
    }

    public void handleLoss(PlayerColor color){
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        // 1. Remove rocket from flightboard
        int board_position = target.getRocket().getPosition();
        flightboard.removeFromBoard(board_position);
        // 2. Set player position to -1 (so that i know not to consider this player in other cases)
        // remember to fix other players positions too!->handled by removeFromBoard
        active_players.remove(target); //todo: we chose to remove target from the active players
        orderActivePlayers();
        // 3. Sell goods at half price
        int value = target.sellGoods() / 2;
        target.addCredits(value);
        // 4. Pay penalty for lost pieces + set penalty to zero
        target.payPenalty();        
        // 5. Deallocate everything i dont need
        target.emptyShip();
        target.setShipReady(true);
    }

    public void destroyComponent(PlayerColor color, int row, int col) throws EmptyExc, InvalidSpaceExc, AlreadyFinishedExc{
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        // 1. Destroy component if possible
        if(!target.isValidShip()){
                target.destroyComponent(row, col);
        }
        else {
            throw new InvalidStateExc(getPlayerFromColor(color).getNickname()+"'s ship is valid; component cannot be destroyed");
        }

        // 2. Check legality 
        target.checkShip();
        if(target.isValidShip()){
            if(prev_state == State.ASSEMBLING){ // first validation
                if(curr_state.canAdvance(this))
                    curr_state.advanceAndStart(this);
            }

            else{
                if(curr_state == State.VALIDATION && prev_state == State.RESOLVING_CARD) // general validation
                    if(curr_state.canAdvance(this)){
                        curr_state = prev_state;
                        prev_state = State.VALIDATION;
                    }
                // resolving_card -> nothing
                context.getCurrentCard().effect(); // Incrementing counter (ex: counter for current meteor)
            }
        }
        else{
            updatePreviousState();
            setState(State.VALIDATION);
        }
    }

    /***SET_UP***/
    public abstract void setSecretPile(InputStream jsonfile) throws IOException;

    public abstract void setDecks(InputStream jsonfile) throws IOException;

    public abstract void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc, InvalidStateExc;

    /**ASSEMBLING**/
    public void pickSecretComponent(PlayerColor color) throws HandFullExc, AlreadyFinishedExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        if (secret_components.isEmpty())
            throw new EmptyExc();
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        Component picked = secret_components.pop();
        target.setCurrentPick(picked);

    }

    public void pickSeenComponent(PlayerColor color, int index) throws HandFullExc, AlreadyFinishedExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        if (seen_components.isEmpty())
            throw new EmptyExc();
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        Component picked = seen_components.remove(index);
        target.setCurrentPick(picked);

    }

    public void weldComponent(PlayerColor color, int row, int col, Orientation orientation) throws InvalidSpaceExc, HandEmptyExc, WrongItemExc{
            if(curr_state != State.ASSEMBLING){
                throw new InvalidStateExc();
            }
            checkInputPlayer(color);
            Player target = starting_player.get(color);
        while(!target.getCurrentPick().getOrientation().equals(orientation)){ //TODO might be improved using a setter for orientation
            target.getCurrentPick().leftRotate();
        }
        target.weldComponent(row, col);

    }
    public abstract void componentToSideBoard(PlayerColor color) throws HandEmptyExc, NoMoreSpaceExc, WrongItemExc; 
    public abstract void componentFromSideBoard(PlayerColor color, int index) throws EmptyExc, HandFullExc, AlreadyFinishedExc;

    public void discardComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(target.getScryDeck().isPresent())
            throw new WrongItemExc();

        target.setFullHand(false);
        Component aux = target.getCurrentPick();
        seen_components.add(aux);
    }

    public void rightRotatePickedComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(target.getScryDeck().isPresent())
            throw new WrongItemExc();
        target.getCurrentPick().rightRotate();
    }
    public void leftRotatePickedComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(target.getScryDeck().isPresent())
            throw new WrongItemExc();
        target.getCurrentPick().leftRotate();
    }

    public abstract void scryPrepDeck(PlayerColor color, int index) throws HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc;

    public abstract void stopScrying(PlayerColor color) throws HandEmptyExc, WrongItemExc;

    public void flipHourGlass(PlayerColor color){
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);
        
        int remaining_flip = hourglass.getRemainingFlips();
        if(remaining_flip == 1 && !target.getShipReady())
            throw new CannotFlipHourglassExc();
        hourglass.flipHourglass();

    }

    public void placeRocket(PlayerColor color, int position) throws HandFullExc, AlreadyFinishedExc, InvalidSpaceExc{
        if(curr_state != State.ASSEMBLING){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(target.getFullHand())
            throw new HandFullExc();
        if(target.getShipReady())
            throw new AlreadyFinishedExc();


        flightboard.placeRocket(position, target.getRocket());
        orderActivePlayers();
        
        target.setShipReady(true);

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }

        
    /**VALIDATION**/
    public void checkLegal(PlayerColor color){
        if(curr_state != State.VALIDATION){
            throw new InvalidStateExc();
        }
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        target.checkShip();

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }


    /**PREPARING_FLIGHT**/
    public abstract void shufflePlayDeck() throws InvalidStateExc;

    //todo:differenziare nei due game; non ci sono alieni nel volo di prova!
    public void addCrewmate(PlayerColor color, int row, int col, int type) throws InvalidStateExc, InvalidComponentExc, InvalidSpaceExc, AlreadyFinishedExc{
        if (curr_state != State.PREPARING_FLIGHT)
            throw new InvalidStateExc();
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        target.addCrewmate(row, col, type);
        if(target.isShipEquipped()){
            target.setShipReady(true);
            if(curr_state.canAdvance(this))
                curr_state.advanceAndStart(this);
        }
    }


    /**FLIGHT**/
    public void drawCard(PlayerColor color) throws InvalidStateExc{
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(curr_state != State.FLIGHT)
            throw new InvalidStateExc();

        orderActivePlayers();

        if(!target.equals(active_players.getFirst()))
            throw new IllegalArgumentException("This player is not first, so he cannot draw a new card");

        context.reset();

        if(curr_state.canAdvance(this)){
            curr_state.advanceAndStart(this);
            return;
        }

        // draw a card
        Card curr_card = flightboard.getPlayDeck().pop();
        this.prev_state = State.FLIGHT;
        this.curr_state = State.RESOLVING_CARD;
        context.setCurrentCard(curr_card); //todo:maybe it can be removed here (done by cards) or removed in cards
        curr_card.effect();
    }

    //TODO: TESTING
    public void effect(PlayerColor color) throws IllegalArgumentException, InvalidStateExc{
        checkInputPlayer(color);
        Player target =  starting_player.get(color);

        if(!curr_state.equals(State.RESOLVING_CARD))
            throw new InvalidStateExc();

        if(!context.getPlayersInvolved().contains(target))
            throw new IllegalArgumentException("This player is not involved");

        context.getCurrentCard().effect();

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }

    public void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws NoMoreToRemoveExc, InvalidStateExc {
        checkInputPlayer(color);
        if(!curr_state.equals(State.RESOLVING_CARD))
            throw new InvalidStateExc();

        starting_player.get(color).improveCriterion(context.getCurrentCriterion(),row_comp,col_comp,row_bat,col_bat);
        if(!getPlayerFromColor(color).getChoiceNeeded())
            effect(color); //if the player cannot improve anymore we can automatically move on TODO we are assuming that this work for every card -> one player improves his stats at a time; if we realize this is not the case we can leverage the handleBatteryInput polymorphism in cards
    }

    public void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num){
        checkInputPlayer(color);
        Player target = starting_player.get(color);

        if(!curr_state.equals(State.RESOLVING_CARD))
            throw new InvalidStateExc();

        if(!context.getPlayersInvolved().contains(target))
            throw new IllegalArgumentException("This player is not involved");

        context.getCurrentCard().handleCrewChoice(this,target,choice,row_bat,col_bat,row_comp,col_comp,num);
    }


    /**ENDGAME**/
    public abstract void assignPodiumBonus() throws InvalidStateExc; 

    public abstract void assignBestShipBonus() throws InvalidStateExc;

    public void sellGoods() throws InvalidStateExc{
        if(curr_state != State.ENDGAME)
            throw new InvalidStateExc();
        for(Player player : active_players){
            if(player.getPosition() > 0){
                int sold = player.sellGoods();
                player.addCredits(sold);
            }
        }
    }

    //todo:probably not needed; it's handled in card package
    public void applyPenalty(){
        if(curr_state != State.ENDGAME)
            throw new InvalidStateExc();
        for(Player player : active_players){
            player.payPenalty();
        }
    }
    public void orderByCredits(){
        if(curr_state != State.ENDGAME)
            throw new InvalidStateExc();
        active_players.sort(Comparator.comparingInt(Player::getCredits).reversed());
    }

    //getter

    public abstract boolean isFirstFlight();

    public State getCurr_state(){return curr_state;}

    public Player getPlayerFromColor(PlayerColor color){
        return starting_player.get(color);
    }

    public FlightBoard getFlightboard() {
        return flightboard;
    }

    public Context getContext() {
        return context;
    }

    public ArrayList<Player> getActive_players() {
        return active_players;
    }

    //testing purposes
    public ArrayDeque<Component> getSecret_components() {
        return new ArrayDeque<>(secret_components);
    }

    public HashMap<PlayerColor, Player> getStarting_player() {
        return starting_player;
    }

    public ArrayList<Component> getSeen_components(){
        return new ArrayList<>(seen_components);
    }



}


/*
              __________________________
              |Steve le...             |
              |     pooooooooii        |
              | Le poissont Steve!     |
              | _______________________|
              |/
>[·___________·]<
    _|    \_
*/
