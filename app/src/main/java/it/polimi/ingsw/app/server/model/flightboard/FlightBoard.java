package it.polimi.ingsw.app.server.model.flightboard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Collections;


import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.cards.Card;

//AUXILIAR CLASS TO AVOID ERRORS
public class FlightBoard{
    private final ArrayList<Rocket> board_track;
    private final int[] starting_positions; //[4th 3rd 2nd 1st] indexes of the relative square, 4th=0 by convention
    private Deque<Card> playdeck;
    private final ArrayList<ArrayList<Card>> scrydecks;

    public FlightBoard(int tracksize, int[] starting_positions){
        // initialize board_track with correct size 
        this.board_track = new ArrayList<>(Collections.nCopies(tracksize,null));
        this.starting_positions = starting_positions;
        // playdeck and scrydecks initialized empty (all null)
        scrydecks = new ArrayList<>(3);
        scrydecks.add(null);
        scrydecks.add(null);
        scrydecks.add(null);
        playdeck = new ArrayDeque<>();
    }

    public ArrayList<Card> getScryDeck(int index) throws DeckAlreadyTakenExc, IllegalArgumentException{
        if(scrydecks.get(index) == null)
            throw new DeckAlreadyTakenExc();
        return scrydecks.get(index);
    }
    
    public Deque<Card> getPlayDeck(){
        return this.playdeck;
    }

    public void setScryDeck(ArrayList<Card> scrydeck, int index){
        scrydecks.set(index, scrydeck);
    }

    public void setPlayDeck(Deque<Card> playdeck){
        this.playdeck = playdeck;
    }

    public void placeRocket(int start_position, Rocket rocket) throws InvalidSpaceExc, IllegalArgumentException{
        if (start_position < 1 || start_position > 4 )
            throw new IllegalArgumentException("There are only 4 starting positions, chose from one of those");
        if (board_track.get(starting_positions[Math.abs(start_position-4)]) != null)
            throw new InvalidStateExc("A player already occupied this position");

        this.board_track.set(this.starting_positions[Math.abs(start_position-4)], rocket);
        rocket.setPosition(this.starting_positions[Math.abs(start_position-4)]);
        //position assignment
        int count=1;
        for(int i=3;i>=0;i--){
            if(board_track.get(starting_positions[i]) != null){
                board_track.get(starting_positions[i]).getPlayer().setPosition(count);
                count++;
            }
        }
    }

    public void removeFromBoard(int index) throws EmptyExc{
        if (board_track.get(index) == null)
            throw new EmptyExc();
        //todo: other players' positions change: this algorithm is unefficient, it has to be replaced with the iteration over the active_players array, obtained via the static getter method (or introduction of game attribute in flightboard)
        int removedPlayerPosition=board_track.get(index).getPlayer().getPosition();
        //we set the removed player position to -1
        board_track.get(index).getPlayer().setPosition(-1);
        //remove player's rocket from board
        board_track.set(index, null);

        for (Rocket rocket : board_track) {
            if (rocket != null && rocket.getPlayer().getPosition() > removedPlayerPosition) { //there's a player and he was behind the removed one
                rocket.getPlayer().setPosition(rocket.getPlayer().getPosition() - 1); //he gains a position
            }
        }
    }

    private void stepForward(Rocket rocket) throws IllegalArgumentException{
        board_track.set(rocket.getPosition(),null);
        int new_position = (rocket.getPosition()+1)%(board_track.size());
        while (board_track.get(new_position)!= null) { // inside a rocket overtakes another
            rocket.getPlayer().setPosition(rocket.getPlayer().getPosition()-1);
            board_track.get(new_position).getPlayer().setPosition(rocket.getPlayer().getPosition()+1);
            new_position=(new_position+1)%(board_track.size());
        }
        rocket.setPosition(new_position);
        board_track.set(new_position, rocket);
    }
    private void stepBackward(Rocket rocket){
        board_track.set(rocket.getPosition(),null);
        int new_position = Math.floorMod(rocket.getPosition()-1,board_track.size()); //this method implements the mathematical "mod", always positive->-1mod25=24
        while (board_track.get(new_position)!= null) { // inside a rocket overtakes another
            rocket.getPlayer().setPosition(rocket.getPlayer().getPosition()+1);
            board_track.get(new_position).getPlayer().setPosition(rocket.getPlayer().getPosition()-1);
            new_position=Math.floorMod(new_position-1,board_track.size());
        }
        rocket.setPosition(new_position);
        board_track.set(new_position, rocket);
    }

    public void moveForward(int steps, Rocket rocket){
        for (int i = 0; i < steps; i++)
            this.stepForward(rocket);
    }

    public void moveBackward(int steps, Rocket rocket){
        for (int i = 0; i < steps; i++)
            this.stepBackward(rocket);
    }

    public ArrayList<Rocket> getBoard_track() { //todo: testing purpose?
        return new ArrayList<>(board_track);
    }
}
