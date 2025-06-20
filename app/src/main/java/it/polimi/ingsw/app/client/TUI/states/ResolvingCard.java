package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.Scanner;

public class ResolvingCard extends TUIState {
    private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightPlayer myPlayer;
    private final LightGame game;

    public ResolvingCard(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
        this.myPlayer = game.getPlayerFromColor(playerColor);
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("RESOLVING CARD");
        game.getContext().getCurrentCard().display();

        if (game.getContext().getPlayersInvolved().contains(myPlayer)){
            System.out.println("Premi invio");
            scanner.nextLine();
            try {
                client.effect(playerColor);
            } catch (IOException e) {
                displayException(e);
            }
            //sono attivo -> handle input relativo alla fase (polimorfismo handleInput su carta?)
        }
        else {
            //Stesso ragionamento per wait state
        }
    }

    @Override
    public void display() {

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
        while (game.getState().equals(State.RESOLVING_CARD)) {
            try {
                //Si potrebbe inserire la possibilità di guardare le navi degli altri. Quando tutti hanno piazzato deve essere interrotta in maniera asincrona.
                //Inserendo un'interazione con l'utente (che sceglie ad esempio quale nave guardare) diventa molto più difficile l'interruzione. Potremmo forse
                //evitare, stampando semplicemente ad intervalli regolari le navi dei giocatori.
                Thread.sleep(10); //TODO abbassare il tempo e inserire una clearscreen per dare l'impressione di refresh ? o qualcosa di simile
                if(count++ == 1000) { //stampiamo ogni 10 secondi ma siamo sempre in ascolto sullo stato...tanto sono letture (?)
                    count = 0;
                    for (LightPlayer p : game.getContext().getPlayersInvolved()) {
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

    @Override
    public View advance() {
        return null;
    }

    @Override
    public void handleInput(String input) {

    }

    @Override
    public TUIState getNextState() {
        return new Flight(model,playerColor,client); //TODO rifletti su quando si va in Validation!;
    }
}
