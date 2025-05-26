package it.polimi.ingsw.app.CLI_CLIENT.game;

import it.polimi.ingsw.app.CLI_CLIENT.FlightBoard;
import it.polimi.ingsw.app.CLI_CLIENT.component.Component;
import it.polimi.ingsw.app.CLI_CLIENT.player.Player;
import it.polimi.ingsw.app.CLI_CLIENT.player.PlayerColor;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;


public abstract class Game {
    protected String type;
    protected State curr_state;
    private State prev_state;
    //private Context context;      //todo: when implement card
    protected HourGlass hourglass;
    protected final HashMap<PlayerColor, Player> starting_player;
    protected final ArrayList<Player> active_players;
    protected FlightBoard flightboard;
    protected final ArrayDeque<Component> secret_components;
    protected final ArrayList<Component> seen_components;

    public Game() {
        curr_state = State.SET_UP;
        //context = new Context(this);
        starting_player = new HashMap<PlayerColor, Player>();
        active_players = new ArrayList<>();
        secret_components = new ArrayDeque<>();
        seen_components = new ArrayList<>();
    }

    /***COMMON***/
    public void setState(State next_state) {
        this.curr_state = next_state;
    }

    public void updatePreviousState() {
        if (curr_state != prev_state)
            prev_state = curr_state;
    }

    public void removeActivePlayer(Player player) {
        active_players.remove(player);
    }

    public void restoreActivePlayer(Player player) {
        active_players.add(player);
    }

    public void orderActivePlayers() {
        active_players.sort(Comparator.comparingInt(Player::getPosition));
    }



    public void destroyComponent(PlayerColor color, int row, int col) {

        Player target = starting_player.get(color);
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

        Player target = starting_player.get(color);
        Component picked = secret_components.pop();
        target.setCurrentPick(picked);

    }

    public void pickSeenComponent(PlayerColor color, int index)  {

        Player target = starting_player.get(color);

        Component picked = seen_components.get(index);
        target.setCurrentPick(picked);
    }

    public void weldComponent(PlayerColor color, int row, int col)  {

        Player target = starting_player.get(color);
        target.weldComponent(row, col);

    }



    public abstract void componentToSideBoard(PlayerColor color);

    public abstract void componentFromSideBoard(PlayerColor color, int index);

    public void discardComponent(PlayerColor color)  {

        Player target = starting_player.get(color);
        target.setFullHand(false);
        Component aux = target.getCurrentPick();
        seen_components.add(aux);
    }

    //todo: with card
    /*
    public abstract void scryPrepDeck(PlayerColor color, int index);

    public abstract void stopScrying(PlayerColor color);
    */
    public void flipHourGlass(PlayerColor color) {
        hourglass.flipHourglass();
    }
    public HourGlass getHourGlass() {
        return hourglass;
    }

    public void placeRocket(PlayerColor color, int position) {
        Player target = starting_player.get(color);
        flightboard.setRocket(target.getRocket(), position);
    }


    /**
     * PREPARING_FLIGHT
     **/
    //  todo:with card :public abstract void shufflePlayDeck() ;

    public void addCrewmate(PlayerColor color, int row, int col, int type) {

        Player target = starting_player.get(color);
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
        for (Player player : active_players) {
            player.payPenalty();
        }
    }


//getter

    public Player getPlayerFromColor(PlayerColor color) {
        return starting_player.get(color);
    }

    public FlightBoard getFlightboard() {
        return flightboard;
    }

    /*public Context getContext() {
        return context;
    }*/

    public ArrayList<Player> getActive_players() {
        return active_players;
    }

    public ArrayList<Component> getSeen_components(){
        return seen_components;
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
