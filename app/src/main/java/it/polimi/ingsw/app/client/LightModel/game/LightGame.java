package it.polimi.ingsw.app.client.LightModel.game;

import it.polimi.ingsw.app.client.LightModel.LightFlightBoard;
import it.polimi.ingsw.app.client.LightModel.card.LightContext;
import it.polimi.ingsw.app.client.LightModel.card.LightContextType;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public abstract class LightGame {
    protected String type;
    protected State curr_state;
    protected final Lock stateLock = new ReentrantLock();
    private State prev_state;
    private LightContext context;
    protected LightHourGlass hourglass;
    protected final HashMap<PlayerColor, LightPlayer> starting_player;
    protected final ArrayList<LightPlayer> active_players;
    protected LightFlightBoard flightboard;
    protected final ArrayDeque<LightComponent> secret_components;
    protected final ArrayList<LightComponent> seen_components;

    public LightGame() {
        curr_state = State.SET_UP;
        //context = new Context(this);
        starting_player = new HashMap<PlayerColor, LightPlayer>();
        active_players = new ArrayList<>();
        secret_components = new ArrayDeque<>();
        seen_components = new ArrayList<>();
        context = new LightContext(this);
    }

    /***COMMON***/
    public void setState(State next_state) {
        synchronized (stateLock) {
            this.curr_state = next_state;
        }
    }

    public State getState() {
        synchronized (stateLock) {
            return curr_state;
        }
    }

    public State getPrev_state(){
        synchronized (stateLock) {
            return prev_state;
        }
    }

    public void setPrevState(State state){
        synchronized (stateLock) {
            this.prev_state = state;
        }
    }

    public void updatePreviousState() {
        if (curr_state != prev_state)
            prev_state = curr_state;
    }

    public void removeActivePlayer(LightPlayer player) {
        active_players.remove(player);
    }

    public void restoreActivePlayer(LightPlayer player) {
        active_players.add(player);
    }

    public void orderActivePlayers() {
        active_players.sort(Comparator.comparingInt(LightPlayer::getPosition));
    }



    public void destroyComponent(PlayerColor color, int row, int col) {

        LightPlayer target = starting_player.get(color);
        // 1. Destroy component
        target.destroyComponent(row, col);

        //todo: controllare se giusto toglierlo
        /*
        // 2. Check legality
        target.checkShip();
        if (target.isValidShip()) {
            if (prev_state == State.ASSEMBLING) { // first validation
                if (curr_state.canAdvance(this))
                    curr_state.advanceAndStart(this);
            } else {
                if (curr_state == State.VALIDATION && prev_state == State.RESOLVING_CARD) // general validation
                    if (curr_state.canAdvance(this)) {
                        curr_state = prev_state;
                        prev_state = State.VALIDATION;
                    }
                // resolving_card -> nothing
                context.getCurrentCard().effect(); // Incrementing counter (ex: counter for current meteor)
            }
        } else {
            updatePreviousState();
            setState(State.VALIDATION);
        }
        */

    }

    /***SET_UP***/ //todo: with card
    //public abstract void setSecretPile(File jsonfile);

    //ublic abstract void setDecks(File jsonfile);

    public abstract void addPlayer(String nickname, PlayerColor color);

    /**
     * ASSEMBLING
     **/
    public void pickSecretComponent(PlayerColor color)  {

        LightPlayer target = starting_player.get(color);
        LightComponent picked = secret_components.pop();
        target.setCurrentPick(picked);

    }

    public void pickSeenComponent(PlayerColor color, int index)  {

        LightPlayer target = starting_player.get(color);

        LightComponent picked = seen_components.get(index);
        target.setCurrentPick(picked);
    }

    public void weldComponent(PlayerColor color, int row, int col)  {

        LightPlayer target = starting_player.get(color);
        target.weldComponent(row, col);

    }

    public void rotatePickedRight(PlayerColor playerColor){
        LightComponent curr=starting_player.get(playerColor).getCurrentPick();
        curr.setOrientation(curr.getOrientation().rightRotate());
    }

    public void rotatePickedLeft(PlayerColor playerColor){
        LightComponent curr=starting_player.get(playerColor).getCurrentPick();
        curr.setOrientation(curr.getOrientation().leftRotate());
    }


    public abstract void componentToSideBoard(PlayerColor color);

    public abstract void componentFromSideBoard(PlayerColor color, int index);

    public void discardComponent(PlayerColor color)  {

        LightPlayer target = starting_player.get(color);
        target.setFullHand(false);
        LightComponent aux = target.getCurrentPick();
        seen_components.add(aux);
    }

    public void clearSeenComponentFromID (int component_ID){
        seen_components.removeIf(c -> c.getComponentID() == component_ID);
    }

    //todo: with card
    /*
    public abstract void scryPrepDeck(PlayerColor color, int index);

    public abstract void stopScrying(PlayerColor color);
    */
    public void flipHourGlass(PlayerColor color) {
        hourglass.flipHourglass();
    }
    public LightHourGlass getHourGlass() {
        return hourglass;
    }

    public void placeRocket(PlayerColor color, int position) {
        LightPlayer target = starting_player.get(color);
        flightboard.setRocket(target.getRocket(), position);
    }


    /**
     * PREPARING_FLIGHT
     **/
    //  todo:with card :public abstract void shufflePlayDeck() ;

    public void addCrewmate(PlayerColor color, int row, int col, int type) {

        LightPlayer target = starting_player.get(color);
        target.addCrewmate(row, col, type);

    }

    /*public void finishPreparing(PlayerColor color){

        Player target = starting_player.get(color);
        target.setShipReady(true);

        if (curr_state.canAdvance(this))
            curr_state.advanceAndStart(this);
    }*/


    /**
     * FLIGHT
     **/
    /* todo:implement with card
    public void drawCard(PlayerColor color) {

        Player target = starting_player.get(color);
        // draw a card
        Card curr_card = flightboard.getPlayDeck().pop();

        context.setCurrentCard(curr_card);
    }*/


    /**
     * ENDGAME
     **/


    public void applyPenalty() {
        for (LightPlayer player : active_players) {
            player.payPenalty();
        }
    }


//getter

    public LightPlayer getPlayerFromColor(PlayerColor color) {
        return starting_player.get(color);
    }

    public PlayerColor getLeaderColor() {
        return active_players.getFirst().getColor();
    }

    public LightFlightBoard getFlightboard() {
        return flightboard;
    }

    /*public Context getContext() {
        return context;
    }*/

    public ArrayList<LightPlayer> getActive_players() {
        return active_players;
    }

    public ArrayList<LightComponent> getSeen_components(){
        return seen_components;
    }

    public void addSeenComponent(LightComponent component){seen_components.add(component);}

    public LightContext getContext() {
        return context;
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
