package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.exceptions.CannotFlipHourglassExc;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.client.TUI.components.ComponentTUI;
import it.polimi.ingsw.app.client.TUI.components.HourGlassTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Assembling extends TUIState {
    private final PlayerColor playerColor;
    private final LightGame game;
    private boolean done = false;

    public Assembling(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client, model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("GALAXY TRUCKER ASSEMBLING");
        display();
    }

    @Override
    public void handleInput(String input) { //TODO rendere solida per input troppo breve (es. solo D)
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        switch (parts[0].toUpperCase()) {
            case "C" -> {
                try {
                    client.pickSecretComponent(playerColor);
                } catch (Exception e) {
                    displayException(e);
                }
            }
            case "B" -> {
                if (parts.length == 2) {
                    try {
                        int idx = Integer.parseInt(parts[1]);
                        try {
                            client.componentFromSideboard(playerColor, idx);
                        } catch (Exception e) {
                            displayException(e);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            case "D" -> {
                if (parts.length == 2) {
                    try {
                        int idx = Integer.parseInt(parts[1]);
                        try {
                            client.pickSeenComponent(playerColor, idx);
                        } catch (Exception e) {
                            displayException(e);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            case "R" -> client.rotatePickedRight();
            case "L" -> client.rotatePickedLeft();
            case "P" -> {
                if (parts.length == 3) {
                    try {
                        int r = Integer.parseInt(parts[1]);
                        int c = Integer.parseInt(parts[2]);
                        try {
                            client.weldComponent(playerColor, r, c, model.getGame().getPlayerFromColor(playerColor).getCurrentPick().getOrientation());
                        } catch (IOException e) {
                            displayException(e);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            case "E" -> {
                try {
                    client.discartComponent(playerColor);
                } catch (IOException e) {
                    displayException(e);
                }
            }
            case "S" -> {
                try {
                    client.componentToSideboard(playerColor);
                } catch (IOException e) {
                    displayException(e);
                }
            }
            case "H" -> {
                try {
                    client.flipHourglass(playerColor); 
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
            case "V" -> {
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
            }
            case "F" -> {
                if (parts.length == 2) {
                    try {
                        int idx = Integer.parseInt(parts[1]);
                        client.placeRocket(playerColor, idx);
                    } catch (IOException e) {
                        displayException(e);
                    }
                }
            }
            default -> {
                System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
                System.out.println("> ");
                break;
            }
        }
    }

    @Override
    public TUIState getNextState() {
        switch (game.getState()){
            case VALIDATION -> {
                return new Validation(model,playerColor,client);
            }
            case PREPARING_FLIGHT -> {
                return new PreparingFlight(model,playerColor,client);
            }
            case FLIGHT ->  {
                return new Flight(model,playerColor,client);
            }
            default -> {return new Validation(model,playerColor,client);} //TODO Shouldn't happen
        }
    }

    @Override
    public void display() { //TODO stampa anche players+colore (e se hanno finito, magari in che posizione hanno piazzato il razzo)
        if(done){
            waitState();
            return;
        }
        //ship
        System.out.println("\nYour ship:");
        ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip());

        //sideBoard
        System.out.println("\nYour sideboard:");
        ArrayList<Optional<LightComponent>> side = game.getPlayerFromColor(playerColor).getShip().getSideboard();
        if (side.isEmpty()) {
            System.out.println("Empty sideboard");
        } else {
            for (int i = 0; i < side.size(); i++) {
                System.out.println("  " + i + ": ");
                side.get(i).ifPresent(ComponentTUI::drawComponent);
                System.out.println();
            }
        }

        //Discard Pile
        System.out.println("\nDiscarded Components:");
        List<LightComponent> disc = game.getSeen_components();
        if (disc.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (int i = 0; i < disc.size(); i++) {
                System.out.print("  " + i + ": ");
                ComponentTUI.drawComponent(disc.get(i));
                System.out.println();
            }
        }
        //currentPick
        System.out.println("\nCurrent Pick:");
        LightComponent pick = game.getPlayerFromColor(playerColor).getCurrentPick();
        if (pick != null) {
            ComponentTUI.drawComponent(pick);
        } else {
            System.out.println("  (none)");
        }

        //remaining time and flips
        int time = model.getGame().getHourGlass().getRemainingTime();
        int flips = model.getGame().getHourGlass().getRemainingFlips();
        System.out.println("\n Hourglass - time: "+time+ " flips: "+flips);

// TODO Print remaining time followed up by the remaining flips

        //instructions                        TODO potremmo aggiungere un comando per refreshare la view di proposito senza fare azioni (ex U per Update)
        System.out.println("\nCommands:");
        System.out.println("  C          -> draw next component"); //ok
        System.out.println("  B i        -> draw component from sideboard (index i)"); //ok in first (non lo fa)
        System.out.println("  D i        -> draw component from discard pile (index i)");
        System.out.println("  R          -> rotate pick right"); //ok
        System.out.println("  L          -> rotate pick left"); //ok
        System.out.println("  P r c      -> place pick at row r, col c"); //ok
        System.out.println("  E          -> discard current pick"); //ok
        System.out.println("  S          -> current pick to sideboard"); //ok in first (non lo fa)
        //System.out.println("  T          -> display remaining time"); // want to put in in general informations
        System.out.println("  H          -> flip hourglass");
        System.out.println("  v color    -> view ship of color"); //ok
        System.out.println("  F i        -> finish assembly and place rocket in position i");
        System.out.print("\n> ");
    }

    @Override
    public void displayException(Exception e) {
        System.out.println(TerminalHelper.ANSI_RED +
                "Error: " + e.getMessage() +
                TerminalHelper.ANSI_RESET);
        System.out.println("Press Enter to retry...");
    }

    @Override
    public void waitState() {
        done = true;
        clearScreen();
        System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait state" + TerminalHelper.ANSI_RESET);
        System.out.println("\nCommands:");
        System.out.println("  H          -> flip hourglass (if still possible)");
        System.out.println("  T          -> display remaining time");
        System.out.println("  v color    -> view ship of color");
        System.out.print("\n> ");

    /*int count = 0;
        while (game.getState().equals(State.ASSEMBLING)) {
            try {
                //Si potrebbe inserire la possibilità di guardare le navi degli altri. Quando tutti hanno piazzato deve essere interrotta in maniera asincrona.
                //Inserendo un'interazione con l'utente (che sceglie ad esempio quale nave guardare) diventa molto più difficile l'interruzione. Potremmo forse
                //evitare, stampando semplicemente ad intervalli regolari le navi dei giocatori.
                Thread.sleep(10); //TODO abbassare il tempo e inserire una clearscreen per dare l'impressione di refresh ? o qualcosa di simile
                if(count++ == 1000) { //stampiamo ogni 10 secondi ma siamo sempre in ascolto sullo stato...tanto sono letture (?)
                    count = 0;
                    for (LightPlayer p : game.getActive_players()) {
                        if (!p.getShipReady()) {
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
        }*/
    }
}

