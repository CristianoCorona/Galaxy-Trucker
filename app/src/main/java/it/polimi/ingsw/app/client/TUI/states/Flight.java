package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Scanner;

public class Flight extends TUIState {

    private final PlayerColor playerColor;
    private final LightGame game;
    private final Scanner scanner = new Scanner(System.in);
    private boolean done = false;
    private LightCard drawn = null;

    public Flight(LightGame game , PlayerColor color){
        this.game = game;
        this.playerColor = color;
    }
    @Override
    public void render() {
        clearScreen();
        printBanner("FLIGHT PHASE");

        //show leader
        PlayerColor leader = game.getLeaderColor();
        System.out.println("Leader: " + leader);
        if(game.getFlightboard().getPlayDeck().isEmpty()) {
            System.out.println("ENDGAME");
            return;
        }

        //draw if you are the leader
        if(!done){
            if(playerColor == leader){
                System.out.println("you are the leader, draw a card (type D)");
            }
            else{
                System.out.println("waiting for leader (" +leader+ ") to draw a card");
            }
        } else{
            System.out.println("Card drawn! pass to resolving (type R)...");
        }

        //show flightboard
        System.out.println("\n--- FLIGHTBOARD  ---");
        FlightBoardTUI.draw(game.getFlightboard() );

        //show your ship
        System.out.println("\n--- YOUR SHIP ---");
        ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip() );

        //show others ship if wanted to
        System.out.println("\nType 'V <color>' to see another player's ship.");
        System.out.println("Available player:" + game.getActive_players());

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
                if(done){
                    System.out.println("You have already drawn a card! Type R to pass to resolving");
                }else if(!playerColor.equals(leader)) {
                    System.out.println("You are not the leader! Wait for the leader to draw a card");
                }else if(game.getFlightboard().getPlayDeck().isEmpty()){
                    System.out.println("The deck is empty! Endgame!");
                }else {
                    drawn= game.getFlightboard().getPlayDeck().getFirst();
                    done=true;
                    System.out.println("Card drawn: " );
                    CardTUI.drawCard(drawn);
                }
                break;
            case "r":
                if(!done){
                    System.out.println("You have not drawn a card yet! Type D to draw a card");
                }
                break;
            case "v":
                if(parts.length < 2){
                    System.out.println("Invalid command! Type V <color>. example: V red");
                }else{
                    try{
                        PlayerColor color = PlayerColor.valueOf(parts[1].toUpperCase());
                        if(!game.getActive_players().contains(color)){
                            System.out.println("Not an active player");
                        }else{
                            System.out.println("--- " + color + "'s SHIP ---");
                            ShipTUI.drawShip(game.getPlayerFromColor(color).getShip() );
                        }
                    }catch(IllegalArgumentException e){
                        System.out.println("Invalid color! Type V <color>. example: V red");
                    }
                }
                break;
            default:
                System.out.println("Invalid command!");

        }
    }

    @Override
    public TUIState getNextState() {
        if(game.getFlightboard().getPlayDeck().isEmpty()){
            return new EndGame(game,playerColor);
        }
        if(done){
            return new ResolvingCard(game,playerColor,drawn);
        }
        return this;
    }

    @Override
    public void display() {

    }

    @Override
    public void displayException(Exception e) {

    }
}
