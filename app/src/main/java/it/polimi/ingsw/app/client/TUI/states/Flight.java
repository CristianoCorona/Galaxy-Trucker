package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Flight extends TUIState {
    //private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightGame game;
    private static Set<LightPlayer> oldActivePlayers = null;

    public Flight(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("FLIGHT");
        display();
    }


    @Override
    public void handleInput(String input) {
        String line = input.trim();
        if(line.isEmpty()) return;
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toLowerCase();
        PlayerColor leader = game.getLeaderColor();

        switch(cmd){
            case "d":
                if(!playerColor.equals(leader)) { //controllo supplementare
                    System.out.println("You are not the leader! Wait for the leader to draw a card");
                    return;
                }
                try {
                    client.drawCard(playerColor);
                }
                catch (IOException e) {
                    displayException(e);
                }
                break;
            case "v":
                if(parts.length < 2){
                    System.out.println("Invalid command! Type V <color>. example: V red");
                }else{
                    try{
                        PlayerColor color = PlayerColor.valueOf(parts[1].toUpperCase());
                        viewShip(game,color);
                    }catch(IllegalArgumentException e){
                        System.out.println("Invalid color! Type V <color>. example: V red");
                    }
                }
                break;
            default:
                System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
        }
    }

    @Override
    public void display() {
        if(!(oldActivePlayers == null)){
            if(!oldActivePlayers.equals(new HashSet<>(game.getActive_players()))){
                System.out.println(TerminalHelper.ANSI_RED + "Bad news...or maybe not. Some players didn't survive last adventure"+TerminalHelper.ANSI_RESET);
                for(LightPlayer p :  oldActivePlayers){
                    if(!game.getActive_players().contains(p)){
                        System.out.println("*Goodbye"+p.getNickname()+"!"); //TODO migliora e pensa a cosa mostrare a chi perde
                    }
                }
            }
        }
        oldActivePlayers = new HashSet<>(game.getActive_players()); //refresh
        //show flightboard
        System.out.println("\n--- FLIGHTBOARD  ---");
        FlightBoardTUI.draw(game.getFlightboard());

        //show your ship
        System.out.println("\n--- YOUR SHIP ---");
        ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip());


        //show leader
        PlayerColor leader = game.getLeaderColor();
        System.out.println("Leader: " + leader);

        //draw if you are the leader
        if (playerColor == leader) {
            System.out.println(TerminalHelper.ANSI_GREEN +"You are the leader! Draw a card to discover your next adventure (type D):" + TerminalHelper.ANSI_RESET);
        } else {
            System.out.println("waiting for leader (" + leader + ") to draw a card");
        }
    }

    @Override
    public TUIState getNextState() {
        if(game.getState().equals(State.RESOLVING_CARD))
            return new ResolvingCard(model,playerColor,client);
        else if(game.getState().equals(State.ENDGAME))
            return new EndGame(model,playerColor,client);
        else throw new RuntimeException("Invalid state!"); //should never happen
    }
}
