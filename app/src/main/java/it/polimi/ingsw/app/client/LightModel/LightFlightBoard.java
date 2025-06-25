package it.polimi.ingsw.app.client.LightModel;


import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.LightModel.player.LightRocket;
import it.polimi.ingsw.app.server.model.cards.Card;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;

public class LightFlightBoard implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int tracksize;
    private List<Optional<LightRocket>> board_track;
    private List<Integer> startingSlots;
    private final int[] starting_positions;
    private List<List<LightCard>> scrydecks = new ArrayList<>();
    private final Boolean[] deckAvailable = new Boolean[3];

    public LightFlightBoard(int tracksize, int[] starting_positions) {
        // initialize board_track with correct size
        this.tracksize = tracksize;
        this.board_track=new ArrayList<>(Collections.nCopies(tracksize,Optional.empty()));
        this.starting_positions = starting_positions;
        for(int i=0;i<3;i++) {
            deckAvailable[i]=true;
        }
    }

    public void updatePositions(Map<LightPlayer, Integer[]> rocketPositions) {
        this.board_track=new ArrayList<>(Collections.nCopies(tracksize,Optional.empty()));

        for(LightPlayer p : rocketPositions.keySet()){
            int pos = rocketPositions.get(p)[0]; //contains rocket_position (literally the box)
            int rank = rocketPositions.get(p)[1]; //contains player position in the ranking
            p.getRocket().setPosition(pos);
            board_track.set(pos,Optional.of(p.getRocket()));
            p.setPosition(rank);
        }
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

    public void placeRocket(LightRocket rocket, int start_position) {
        this.board_track.set(this.starting_positions[Math.abs(start_position-4)], Optional.of(rocket));
        rocket.setPosition(this.starting_positions[Math.abs(start_position-4)]);
        //position assignment
        int count=1;
        for(int i=3;i>=0;i--){
            if(board_track.get(starting_positions[i]).isPresent()){
                board_track.get(starting_positions[i]).get().getPlayer().setPosition(count);
                count++;
            }
        }
    }

    public void setScryDeckAvailable(int index,boolean available){ //it's like putting down the deck; now it can be taken
        deckAvailable[index] = available;
    }

    public void initScryDeck(List<LightCard> deck){
        scrydecks.add(deck);
        //boolean set true in the class constructor
    }

    public Optional<List<LightCard>> getScryDeck(int index) {
        if(deckAvailable[index])
            return Optional.of(scrydecks.get(index));
        else
            return Optional.empty();
    }
}




