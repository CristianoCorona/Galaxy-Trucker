package it.polimi.ingsw.app.client.LightModel;


import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.player.LightRocket;
import it.polimi.ingsw.app.server.model.cards.Card;

import java.io.Serializable;
import java.util.*;

public class LightFlightBoard implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int tracksize;
    private final List<Optional<LightRocket>> board_track;
    private List<Integer> startingSlots;
    private final int[] starting_positions;
    Deque<LightCard> playdeck;
    private final ArrayList<ArrayList<LightCard>> scrydecks;

    public LightFlightBoard(int tracksize, int[] starting_positions) {
        // initialize board_track with correct size
        this.tracksize = tracksize;
        this.board_track=new ArrayList<>(Collections.nCopies(tracksize,Optional.empty()));
        this.starting_positions = starting_positions;

        scrydecks = new ArrayList<>(3);
        scrydecks.add(null);
        scrydecks.add(null);
        scrydecks.add(null);

        playdeck = new ArrayDeque<>();
    }

    //I only need setRocket() and removeRocket  to place(or move) or remove a rocket at the given track index
    public void setRocket(LightRocket rocket, int index){
        board_track.set(index,Optional.ofNullable(rocket));
    }

    public void removeRocket(int index){
        board_track.set(index,null);
    }

    public int getTracksize() {
        return tracksize;
    }

    public List<Optional<LightRocket>> getBoard_track() {
        return Collections.unmodifiableList(board_track);
    }



    public int[] getStartingSlots() {
        return starting_positions;
    }

    public Deque<LightCard> getPlayDeck(){
        return this.playdeck;
    }

    public void setScryDeck(ArrayList<LightCard> scrydeck, int index){
        scrydecks.set(index, scrydeck);
    }

    public void setPlayDeck(Deque<LightCard> playdeck){
        this.playdeck = playdeck;
    }
}




