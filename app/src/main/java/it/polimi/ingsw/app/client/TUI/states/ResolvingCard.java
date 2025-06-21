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

public class ResolvingCard extends TUIState {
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
        game.getContext().getCurrentCard().display(); //to leverage Visitor

        if (game.getContext().getPlayersInvolved().contains(myPlayer)){
            System.out.println("Type \"done\": when you are ready");
            //sono attivo -> handle input relativo alla fase (polimorfismo handleInput su carta?)
        }
        else {
            //Stesso ragionamento per wait state
        }
    }

    @Override
    public void display() {
        //if choice needed
            //if i'm involved
                //currChoice.displayChoice()
        //else
            //waitState
        render();
    }

    @Override
    public void waitState() {
    }

    @Override
    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].equalsIgnoreCase("v")) { //View Ship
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
        try { //TODO potremmo sfruttare visitor+polimorfismo su carta
            client.effect(playerColor);
        } catch (IOException e) {
            displayException(e);
        }
    }

    @Override
    public TUIState getNextState() {
        return new Flight(model,playerColor,client); //TODO rifletti su quando si va in Validation!
    }
}
