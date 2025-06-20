package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.Scanner;

public class Flight extends TUIState {
    private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightGame game;

    public Flight(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("FLIGHT");

        //show flightboard
        System.out.println("\n--- FLIGHTBOARD  ---");
        FlightBoardTUI.draw(game.getFlightboard());

        //show your ship
        System.out.println("\n--- YOUR SHIP ---");
        ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip());


        //show leader
        PlayerColor leader = game.getLeaderColor();
        System.out.println("Leader: " + leader);
        if (game.getFlightboard().getPlayDeck().isEmpty()) {
            System.out.println("ENDGAME");
            return;
        }

        //draw if you are the leader
        if (playerColor == leader) {
            System.out.println("you are the leader, draw a card (type D)");
            handleInput(scanner.nextLine());
        } else {
            System.out.println("waiting for leader (" + leader + ") to draw a card");
            return;
        }
        /*
        //show others ship if wanted to
        System.out.println("\nType 'V <color>' to see another player's ship.");
        System.out.println("Available player:" + game.getActive_players());*/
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
                /*}else {
                    drawn= game.getFlightboard().getPlayDeck().getFirst();
                    done=true;
                    System.out.println("Card drawn: " );
                    CardTUI.drawCard(drawn);
                }*/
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
    public void display() {

    }

    @Override
    public void displayException(Exception e) {

    }

    @Override
    public TUIState getNextState() {
        return null;
    }

    @Override
    public void waitState(){
        System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait state" + TerminalHelper.ANSI_RESET);
        int count = 0;
        while (game.getState().equals(State.FLIGHT)) {
            try {
                //Si potrebbe inserire la possibilità di guardare le navi degli altri. Quando tutti hanno piazzato deve essere interrotta in maniera asincrona.
                //Inserendo un'interazione con l'utente (che sceglie ad esempio quale nave guardare) diventa molto più difficile l'interruzione. Potremmo forse
                //evitare, stampando semplicemente ad intervalli regolari le navi dei giocatori.
                Thread.sleep(10); //TODO abbassare il tempo e inserire una clearscreen per dare l'impressione di refresh ? o qualcosa di simile
                if(count++ == 1000) { //stampiamo ogni 10 secondi ma siamo sempre in ascolto sullo stato...tanto sono letture (?)
                    count = 0;
                    for (LightPlayer p : game.getActive_players()) {
                        //stampo le navi dei giocatori
                            System.out.println(TerminalHelper.ANSI_MAGENTA + "Player: " + p.getNickname() + TerminalHelper.ANSI_RESET);
                            ShipTUI.drawShip(p.getShip());
                            System.out.print("\n\n\n");
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
