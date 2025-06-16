package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.card.LightContext;
import it.polimi.ingsw.app.client.LightModel.card.LightContextType;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Scanner;

public class ResolvingCard extends TUIState {

    private final PlayerColor color;
    private final LightGame game;
    private final Scanner scanner = new Scanner(System.in);

    public ResolvingCard(LightGame game, PlayerColor color){
        this.color = color;
        this.game = game;
    }
    @Override
    public void render() {
        clearScreen();
        printBanner("RESOLVING CARD");
        LightCard card = game.getContext().getCurrentCard();

        //show card
        System.out.println("--- CARD ---");
        CardTUI.drawCard(card);

        //

    }

    @Override
    public void handleInput(String input) {

    }

    @Override
    public TUIState getNextState() {
        LightContextType context = game.getContext().getCurrentContextType();
        if(context != LightContextType.END){
            return this;
        }
        return new Flight(game,color);
    }
}
