package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Scanner;

public class ResolvingCard extends TUIState {
    private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightGame game;

    public ResolvingCard(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("RESOLVING CARD");
    }

    @Override
    public void display() {

    }

    @Override
    public void displayException(Exception e) {

    }

    @Override
    public void waitState() {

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
        return null;
    }
}
