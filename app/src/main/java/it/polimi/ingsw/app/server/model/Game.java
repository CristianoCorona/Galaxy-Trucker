package it.polimi.ingsw.app.server.model;

import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.HashMap;

import it.polimi.ingsw.app.server.exceptions.NoMoreSpaceExc;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class Game{
    protected String type;
    private State curr_state;
    protected final HashMap<PlayerColor, Player> starting_player;
    protected final ArrayList<PlayerColor> active_players;
    protected FlightBoard flightboard;
    protected final PriorityQueue<Component> secret_components;
    protected final ArrayList<Component> seen_components;

    public Game(){
        curr_state = State.SET_UP;
        starting_player = new HashMap<PlayerColor, Player>();
        active_players = new ArrayList<>();
        secret_components = new PriorityQueue<>();
        seen_components = new ArrayList<>();

        
        // IN SUBCLASSES:
        // TODO: Initialize all pieces from .json
        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
    }

    public void setState(State next_state){
        this.curr_state = next_state;
    }
    public void removeActivePlayer(String nickname){
        boolean ispresent = false;
        PlayerColor color;
        for(HashMap.Entry<PlayerColor, Player> entry :starting_player.entrySet()){
            if(entry.getValue().getNickname() == nickname){
                ispresent = true;
                color = entry.getKey();
                if(!active_players.contains(color))
                    throw new IllegalArgumentException("This player is already inactive");
                active_players.remove(color);
            }
        }
        if (ispresent == false)
            throw new IllegalArgumentException("This player is not in the Game");
    }
    public void restoreActivePlayer(String nickname){
        boolean ispresent = false;
        PlayerColor color;
        for(HashMap.Entry<PlayerColor, Player> entry :starting_player.entrySet()){
            if(entry.getValue().getNickname() == nickname){
                ispresent = true;
                color = entry.getKey();
                if(active_players.contains(color))
                    throw new IllegalArgumentException("This player is already active");
                active_players.add(color);
            }
        }
        if (ispresent == false)
            throw new IllegalArgumentException("This player is not in the Game");
    }
    public void orderActivePlayer(){}

    /***SET_UP***/
    public abstract void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc;
}

