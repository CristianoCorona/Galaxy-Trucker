package it.polimi.ingsw.app.server.model.flightboard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.cards.Card;

//AUXILIAR CLASS TO AVOID ERRORDS
public class FlightBoard{
    private final ArrayList<Rocket> board_track;
    private final int[] starting_positions; //[4th 3rd 2nd 1st] indexes of the relative square, 4th=0 by convention
    private Deque<Card> playdeck;
    private final ArrayList<ArrayList<Card>> scrydecks;

    public FlightBoard(int tracksize, int[] starting_positions){
        // initialize board_track with correct size 
        this.board_track = new ArrayList<>(tracksize);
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
        if (board_track.get(this.starting_positions[Math.abs(start_position-4)]) != null)
            throw new InvalidSpaceExc();

        this.board_track.set(this.starting_positions[Math.abs(start_position-4)], rocket);
        rocket.setPosition(this.starting_positions[Math.abs(start_position-4)]);
        rocket.getPlayer().setPosition(start_position); //todo: if there is just 1 player, he should be 1st even if he starts on the 4th square!
    }

    public void removeFromBoard(int position) throws EmptyExc{
        if (board_track.get(position) == null)
            throw new EmptyExc();

        this.board_track.set(position, null);
    }

    private void stepForward(Rocket rocket) throws IllegalArgumentException{
        this.removeFromBoard(rocket.getPosition());
        int new_position = rocket.getPosition()+1;
        for (; board_track.get(new_position)!= null; new_position++) { // inside a rocket overtakes another
            if(rocket.getPosition() >= this.board_track.size())
                new_position = 0;
            rocket.getPlayer().setPosition(rocket.getPlayer().getPosition()+1);
            board_track.get(new_position).setPosition(rocket.getPlayer().getPosition()+1);
        }
        rocket.setPosition(new_position);
        board_track.set(new_position, rocket);
    }
    private void stepBackward(Rocket rocket){
        this.removeFromBoard(rocket.getPosition());
        int new_position = rocket.getPosition()-1;
        for (; board_track.get(new_position)!= null; new_position--) { // inside a rocket overtakes another
            if(rocket.getPosition() <= 0) 
                new_position = board_track.size();
            rocket.getPlayer().setPosition(rocket.getPlayer().getPosition()-1);
            board_track.get(new_position).setPosition(rocket.getPlayer().getPosition()-1);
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
