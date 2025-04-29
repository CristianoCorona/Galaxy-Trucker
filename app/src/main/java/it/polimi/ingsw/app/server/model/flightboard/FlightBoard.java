package it.polimi.ingsw.app.server.model.flightboard;

import java.util.ArrayList;
import java.util.Deque;

import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.player.*;
import it.polimi.ingsw.app.server.model.cards.Card;

//AUXILIAR CLASS TO AVOID ERRORDS
public class FlightBoard{
    ArrayList<Rocket> board_track;
    Deque<Card> playdeck;
    ArrayList<ArrayList<Card>> scrydecks;

    public FlightBoard(int tracksize, int[] starting_positions){
        // playdeck and scrydecks initialized empty
    }

    public ArrayList<Card> getScryDeck(int index)throws DeckAlreadyTakenExc, IllegalArgumentException{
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

    public void placeRocket(int position, Rocket rocket) throws InvalidSpaceExc, IllegalArgumentException{
    }

    public void removeFromBoard(int position) throws EmptyExc{
    }
}
