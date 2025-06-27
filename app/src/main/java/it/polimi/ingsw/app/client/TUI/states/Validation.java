package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;


public class Validation extends TUIState {
    private boolean done = false;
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

        if(parts[0].equalsIgnoreCase("V")) { //view ship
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
            return;
        }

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
        }
    }

    @Override
    public void display() {
        if(done){
            System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait for your fellas to make their ship compliant with the law" + TerminalHelper.ANSI_RESET);
            System.out.println("  v color    -> view ship of color");
        }
        else {
            ShipTUI.drawShip(game.getPlayerFromColor(playerColor).getShip());
            System.out.print(TerminalHelper.ANSI_MAGENTA + "Your ship is " + TerminalHelper.ANSI_RESET);
            if (game.getPlayerFromColor(playerColor).getValidShip()) { //Nave valida
                System.out.println(TerminalHelper.ANSI_GREEN + "valid");
                waitState();
            } else {
                System.out.println(TerminalHelper.ANSI_RED + " not valid" + TerminalHelper.ANSI_RESET);
                System.out.println(TerminalHelper.ANSI_MAGENTA + "Destroy components in order to make the ship valid! (Type \"r c\" and press enter:)" + TerminalHelper.ANSI_RESET); //TODO magari stampiamo in breve le regole
                System.out.print("\n> ");
            }
        }
    }

    @Override
    public void waitState() {
        done = true;
        display();
    }

    @Override
    public TUIState getNextState() {
        if(game.getState().equals(State.PREPARING_FLIGHT)){
            return new PreparingFlight(model, playerColor, client);
        }
        else if(game.getState().equals(State.FLIGHT)){
            return new Flight(model,playerColor,client);
        }
        else if(game.getState().equals(State.RESOLVING_CARD)){
            return new ResolvingCard(model,playerColor,client);
        } else if(game.getState().equals(State.ENDGAME)){
            return new EndGame(model,playerColor,client);
        } else
            throw new IllegalStateException();
    }
}
