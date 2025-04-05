package it.polimi.ingsw.app.server.model;

import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.HashMap;

import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class Game{
    protected String type;
    private State curr_state;
    private final HashMap<PlayerColor, Player> starting_player;
    private final ArrayList<PlayerColor> active_players;
    private final FlightBoard flightboard;
    private final PriorityQueue<Component> secret_components;
    private final ArrayList<Component> seen_components;

    public Game(){
        curr_state = State.SET_UP;
        starting_player = new HashMap<PlayerColor, Player>();
        active_players = new ArrayList<>();
        secret_components = new PriorityQueue<>();
        seen_components = new ArrayList<>();

        // TODO: Initialize all pieces from .json
        
        // IN SUBCLASSES:
        // TODO: Initialize decks for FlightBoard
        // TODO: Flightboard initialized in FirstFlight and IntermediateFlight 
    }

    public void setState(State next_state){
        this.curr_state = next_state;
    }

    public void addPlayer(String nickname, PlayerColor color){
        // Add player to lists
    }

    public void removeActivePlayer(String nickname){}
    public void restoreActivePlayer(String nickname){}

}

