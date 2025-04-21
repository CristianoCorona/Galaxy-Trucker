package it.polimi.ingsw.app.server.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.flightboard.*;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class Game{
    protected String type;
    protected State curr_state;
    private State prev_state;
    private Context context;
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
    public void setState(State next_state){
        this.curr_state = next_state;
    }

    public void updatePreviousState(){
        if(curr_state != prev_state)
        prev_state = curr_state;
    }

    public void removeActivePlayer(String nickname){
        for(Player player : active_players){
            if(player.getNickname() == nickname)
                active_players.remove(player);
            else
                throw new IllegalArgumentException("This player is already inactive or is not present");
        }
    }

    public void restoreActivePlayer(String nickname){
        boolean ispresent = false;
        for(HashMap.Entry<PlayerColor, Player> entry :starting_player.entrySet()){
            if(entry.getValue().getNickname() == nickname)
                ispresent = true;
        }
        if (ispresent == false)
            throw new IllegalArgumentException("This player is not in the Game");

        for(Player player : active_players){
            if(player.getNickname() == nickname)
                throw new IllegalArgumentException("This player is already active");
            else
                active_players.remove(player);
        }
    }
    
    public void orderActivePlayer(){
        active_players.sort(Comparator.comparingInt(Player::getPosition));
    }

    public void handleLoss(PlayerColor color){
        if (secret_components.isEmpty())
            throw new EmptyExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        // 1. Remove rocket from flightboard
        int board_position = target.getRocket().getPosition();
        flightboard.removeFromBoard(board_position);
        // 2. Set player position to -1 (so that i know not to consider this player in other cases)
        // remember to fix other players positions too!
        orderActivePlayer();
        for (; board_position < active_players.size(); board_position++)
            active_players.get(board_position+1).setPosition(board_position-1);
        target.setPosition(-1);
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
        if (secret_components.isEmpty())
            throw new EmptyExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        // 1. Destroy component if possible
        if(!(curr_state == State.VALIDATION && target.isValidShip() == true)){
            try{
                target.destroyComponent(row, col);
            } 
            catch(EmptyExc e){
                throw e;
            }
            catch(InvalidSpadeceExc e){
                throw e;
            }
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
    public abstract void setSecretPile();
    public abstract void setDecks();
    public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc{
        if(curr_state != State.SET_UP)
            throw new IllegalArgumentException("Game already started, can't add new players");
    }

    /**ASSEMBLING**/
    public void pickSecretComponent(PlayerColor color) throws HandFullExc, AlreadyFinishedExc{
        if (secret_components.isEmpty())
            throw new EmptyExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        Component picked = secret_components.pop();
        try {
            target.setCurrentPick(picked);
        } 
        catch (HandFullExc e) {
            throw e;
        }
        catch (AlreadyFinishedExc e){
            throw e;
        }
    }

    public void pickSeenComponent(PlayerColor color, int index) throws HandFullExc, AlreadyFinishedExc{
        if (seen_components.isEmpty())
            throw new EmptyExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        Component picked = seen_components.get(index);
        try {
            target.setCurrentPick(picked);
        } 
        catch (HandFullExc e) {
            throw e;
        }
        catch (AlreadyFinishedExc e){
            throw e;
        }
    }

    public void weldComponent(PlayerColor color, int row, int col) throws InvalidSpaceExc, HandEmptyExc, WrongItemExc{
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");
        
        try{
            target.weldComponent(row, col);
        }
        catch(InvalidSpaceExc e){
            throw e;
        }
        catch(HandEmptyExc e){
            throw e;
        }
        catch(WrongItemExc e){
            throw e;
        }
    }
    public abstract void componentToSideBoard(PlayerColor color) throws HandEmptyExc, NoMoreSpaceExc, WrongItemExc; 
    public abstract void componentFromSideBoard(PlayerColor color, int index) throws InvalidSpaceExc, HandFullExc, AlreadyFinishedExc;

    public void discartComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
         if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(!target.getScryDeck().isEmpty())
            throw new WrongItemExc();

        target.setFullHand(false);
        Component aux = target.getCurrentPick();
        seen_components.add(aux);
    }

    public void rightRotatePickedComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
         if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(!target.getScryDeck().isEmpty())
            throw new WrongItemExc();
        target.getCurrentPick().rightRotate();
    }
    public void leftRotatePickedComponent(PlayerColor color) throws HandEmptyExc, WrongItemExc{
         if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(!target.getScryDeck().isEmpty())
            throw new WrongItemExc();
        target.getCurrentPick().leftRotate();
    }

    public void scryPrepDeck(PlayerColor color, int index) throws HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc{
         if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(target.getFullHand())
            throw new HandFullExc();
        if(target.isShipReady())
            throw new AlreadyFinishedExc();

        try {
            ArrayList<Card> scry_deck = flightboard.getScryDeck(index);
            target.setScryDeck(scry_deck);
            target.setDeckIndex(index);
        } 
        catch (DeckAlreadyTakenExc e) {
            throw e;
        }
        catch (IllegalArgumentException e){
            throw e;
        }

    }

    public void stopScrying(PlayerColor color) throws HandEmptyExc, WrongItemExc{
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(!target.getFullHand())
            throw new HandEmptyExc();
        if(target.getScryDeck().isEmpty())
            throw new WrongItemExc();
        
        ArrayList<Card> aux = target.getScryDeck().get();
        flightboard.setScryDeck(aux, target.getDeckIndex());
        target.setScryDeck(null);
        target.setDeckIndex(-1);
    }

    public void flipHourGlass(PlayerColor color){
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");
        
        int remaining_flip = hourglass.getRemainingFlips();
        if(remaining_flip == 1 && !target.isShipReady())
            throw new CannotFlipHourglassExc();
        try {
            hourglass.flipHourglass();
        } catch (CannotFlipHourglassExc e) {
            throw e;
        }
    }

    public void placeRocket(PlayerColor color, int position) throws HandFullExc, AlreadyFinishedExc, InvalidSpaceExc{
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(target.getFullHand())
            throw new HandFullExc();
        if(target.isShipReady())
            throw new AlreadyFinishedExc();

        try {
            flightboard.placeRocket(position, target.getRocket());
        } 
        catch (InvalidSpaceExc e) {
            throw e;
        }
        catch (IllegalArgumentException e) {
            throw e;
        }
        
        target.setShipReady(true);

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }

        
    /**VALIDATION**/
    public void checkLegal(PlayerColor color){
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        target.checkShip();

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }


    /**PREPARING_FLIGHT**/
    public abstract void shufflePlayDeck() throws IllegalStateException;

    public void addCrewmate(PlayerColor color, int row, int col, int type) throws InvalidStateExc, InvalidComponentExc, InvalidSpaceExc, AlreadyFinishedExc{
        if (curr_state != State.PREPARING_FLIGHT)
            throw new InvalidStateExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        try{
            target.addCrewmate(row, col, type);
        } 
        catch(AlreadyFinishedExc e){
            throw e;
        }
        catch(InvalidComponentExc e){
            throw e;
        }
        catch(InvalidSpaceExc e){
            throw e;
        }
        catch(IllegalArgumentException e){ //invalid type
            throw e;
        }
    }

    public void finishPreparing(PlayerColor color) throws InvalidStateExc, AlreadyFinishedExc, CannotAdvanceExc{
        if (curr_state != State.PREPARING_FLIGHT)
            throw new InvalidStateExc();
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        // check if already ready
        if(target.isShipReady())
            throw new AlreadyFinishedExc();
        // check if ship is valid (has placed all the token required)
        if(!target.isValidShip())
            throw new CannotAdvanceExc();

        target.setShipReady(true);

        if(curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }


    /**FLIGHT**/
    public void drawCard(PlayerColor color) throws InvalidStateExc{ 
        if (!starting_player.containsKey(color))
            throw new IllegalArgumentException("This color is not in the game");

        Player target = starting_player.get(color);

        if(!active_players.contains(target))
            throw new IllegalArgumentException("This player is not active");

        if(curr_state != State.FLIGHT)
            throw new InvalidStateExc();

        if(!target.equals(active_players.get(0)))
            throw new IllegalArgumentException("This player is not first, so he cannot draw a new card");

        if(curr_state.canAdvance(this)){
            curr_state.advanceAndStart(this);
            return;
        }

        // draw a card
        Card curr_card = flightboard.getPlayDeck().pop();
        context.setCurrentCard(curr_card);
    }


    /**ENDGAME**/
    public abstract void assignPodiumBonus() throws IllegalStateException; 

    public abstract void assignBestShipBonus() throws IllegalStateException;

    public void sellGoods() throws IllegalStateException{
        if(curr_state != State.ENDGAME)
            throw new IllegalStateException();
        for(Player player : active_players){
            if(player.getPosition() > 0){
                int sold = player.sellGoods();
                player.addCredits(sold);
            }
        }
    }

    public void applyPenalty(){
        if(curr_state != State.ENDGAME)
            throw new IllegalStateException();
        for(Player player : active_players){
            player.payPenalty();
        }
    }
    public void orderByCredits(){
        if(curr_state != State.ENDGAME)
            throw new IllegalStateException();
        active_players.sort(Comparator.comparingInt(Player::countExposedConnectors));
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
