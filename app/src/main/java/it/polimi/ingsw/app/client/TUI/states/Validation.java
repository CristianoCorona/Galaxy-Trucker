package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.Scanner;

public class Validation extends TUIState {
    private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightGame game;

    public Validation(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render(){
        clearScreen();
        printBanner("VALIDATION");
        display();
    }

    @Override
    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        try{
            int x =  Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            try{
                client.destroyComponent(playerColor,x,y);
            } catch (IOException e) {
                displayException(e);
            }
        } catch(NumberFormatException e){
            System.out.println(TerminalHelper.ANSI_RED + "Please type two integer numbers" + TerminalHelper.ANSI_RESET);
            handleInput(scanner.nextLine());
        }
    }

    @Override
    public void display() {
        ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip());
        System.out.print(TerminalHelper.ANSI_MAGENTA + "Your ship is " + TerminalHelper.ANSI_RESET);
            if(game.getPlayerFromColor(playerColor).getValidShip()){ //Nave valida
                System.out.println(TerminalHelper.ANSI_GREEN + "valid" );
                System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait for your fellas to make their ship compliant with the law");
                waitState();
            }
            else{
                System.out.println(TerminalHelper.ANSI_RED + " not valid" + TerminalHelper.ANSI_RESET);
                System.out.println(TerminalHelper.ANSI_MAGENTA + "Destroy components in order to make the ship valid! (Type \"r c\" and press enter:)"); //TODO magari stampiamo in breve le regole
                System.out.print("\n> ");
                handleInput(scanner.nextLine());
            }
    }

    @Override
    public void displayException(Exception e) {
        System.out.println(TerminalHelper.ANSI_RED +
                "Error: " + e.getMessage() +
                TerminalHelper.ANSI_RESET);
        System.out.println("Press Enter to retry...");
        scanner.nextLine();
        clearScreen();
        display();
    }

    @Override
    public void waitState() {
        System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait state" + TerminalHelper.ANSI_RESET);
        int count = 0;
        while (game.getState().equals(State.VALIDATION)) {
            try {
                //Si potrebbe inserire la possibilità di guardare le navi degli altri. Quando tutti hanno piazzato deve essere interrotta in maniera asincrona.
                //Inserendo un'interazione con l'utente (che sceglie ad esempio quale nave guardare) diventa molto più difficile l'interruzione. Potremmo forse
                //evitare, stampando semplicemente ad intervalli regolari le navi dei giocatori.
                Thread.sleep(10); //TODO abbassare il tempo e inserire una clearscreen per dare l'impressione di refresh ? o qualcosa di simile
                if(count++ == 1000) { //stampiamo ogni 10 secondi ma siamo sempre in ascolto sullo stato...tanto sono letture (?)
                    count = 0;
                    for (LightPlayer p : game.getActive_players()) {
                        if (!p.getValidShip()) { //stampo la nave dei giocatori la cui nave non è ancora valida
                            System.out.println(TerminalHelper.ANSI_MAGENTA + "Player: " + p.getNickname() + TerminalHelper.ANSI_RESET);
                            ShipTUI.drawShip(p.getShip());
                            System.out.print("\n\n\n");
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    @Override
    public TUIState getNextState() {
        if(game.getState().equals(State.PREPARING_FLIGHT)){
            return new PreparingFlight(model, playerColor, client);
        }
        else if(game.getState().equals(State.FLIGHT)){
            return new Flight(model,playerColor,client);
        }
        else
            throw new IllegalStateException();
    }
}
