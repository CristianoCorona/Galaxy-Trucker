package it.polimi.ingsw.app.server.controller;

import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.game.FirstFlight;
import it.polimi.ingsw.app.server.model.game.IntermediateFlight;
import it.polimi.ingsw.app.server.exceptions.*;

public class Controller {
    private Game game;
    private String gameType;
    public boolean game_created;

    public Controller(){
        game_created = false;
    }

    public void createGame(String game_type) throws IllegalArgumentException, GameAlreadyStartedExc {
        if (game_created)
            throw new GameAlreadyStartedExc();

        switch (game_type) {
            case "FirstFlight":
                this.gameType = game_type;
                game = new FirstFlight();
                break;
            case "IntermediateFlight":
                this.gameType = game_type;
                game = new IntermediateFlight();
                break;
            default:
                throw new IllegalArgumentException("Invalid game_type");
        }
        game_created=true;
    }

    // Can be modified to implement multi-lobby. Adding the game code as parameter will make sure the correct game reference is used.
    public Game getGame() {
       return this.game; 
    }
    public String getGameType() {return  this.gameType;}
}
