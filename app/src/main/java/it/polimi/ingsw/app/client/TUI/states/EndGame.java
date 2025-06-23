package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Scanner;

public class EndGame extends TUIState {
    private final LightGame game;
    private final PlayerColor color;
    private int credits;

    //private final Scanner scanner = new Scanner(System.in);

    public EndGame(ModelUpdater model, PlayerColor color,Client client){
        super(client,model);
        this.color = color;
        this.game = model.getGame();
        credits = game.getPlayerFromColor(color).getCredits();
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("ENDGAME");

        if(game.getActive_players().isEmpty()){
            System.out.println(TerminalHelper.ANSI_RED + "Oh no! No traveller survived the galaxy adventure :(" +TerminalHelper.ANSI_RESET);
            return;
        }

        //reward and penalty
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println("Total credits: " + credits);
        if(credits > 0){
            System.out.println("You are cool!");
        }else{
            System.out.println("You are cool but you lost some credits, better luck next time! :(!");
        }
        for(LightPlayer p : game.getActive_players()){      //todo: mi servono active player o altro?
            System.out.println(">" + p.getColor() + ": " + p.getCredits() + " credits");
        }
        System.out.println("Thanks for playing! :D");
        System.out.println("Press Enter to esc");
        //TODO da rivedere
    }

    @Override
    public void handleInput(String input) {
    }

    @Override
    public TUIState getNextState() {
        System.out.println("Partita finita!");
        throw new RuntimeException("FINITAAA");
    }
    @Override
    public void display() {

    }

    @Override
    public void displayException(Exception e) {

    }

}
