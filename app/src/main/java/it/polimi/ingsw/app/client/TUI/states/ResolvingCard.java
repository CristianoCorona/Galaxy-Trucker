package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.card.LightCard;
import it.polimi.ingsw.app.client.LightModel.card.LightContext;
import it.polimi.ingsw.app.client.LightModel.card.LightContextType;
import it.polimi.ingsw.app.client.LightModel.card.LightCriterionType;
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
import javafx.scene.effect.Light;

import java.io.IOException;

public class ResolvingCard extends TUIState {
    private final PlayerColor playerColor;
    private final LightPlayer myPlayer;
    private final LightGame game;
    private static boolean choiceNeeded = false;
    private static boolean ready = false;

    public static void setReady(){ ready = true;} //To use when the player can directly call "effect"

    public static void setChoiceNeeded(){ choiceNeeded = true;}

    public ResolvingCard(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
        this.myPlayer = game.getPlayerFromColor(playerColor);
    }

    @Override
    public void render() { //visitor
        clearScreen();
        LightCard.setView(this);
        display();
    }

    @Override
    public void display() {
        LightContext context = game.getContext();
        LightCard card = context.getCurrentCard();
        printBanner("RESOLVING CARD");

        if(context.getPlayersInvolved().contains(myPlayer)) {
            if(context.getCurrentContextType().equals(LightContextType.CHOICE)){
                choiceNeeded = true;
                card.displayChoice();
            }
            else
                card.display();
        }
        else
            waitState();
    }

    @Override
    public void waitState() {
        CardTUI.drawCard(game.getContext().getCurrentCard());
        System.out.println(TerminalHelper.ANSI_MAGENTA + "Players involved:");
        for(LightPlayer p : game.getContext().getPlayersInvolved()){
            System.out.println("* "+p.getRocket().getColor());
            ShipTUI.drawShip(p.getShip());
            if(!game.getContext().getCurrentCriterion().equals(LightCriterionType.NO_CRITERION)) {
                System.out.println(TerminalHelper.ANSI_CYAN + "Current criterion: " + TerminalHelper.ANSI_RESET + game.getContext().getCurrentCriterion());
                System.out.println(TerminalHelper.ANSI_CYAN + "Player value: " + TerminalHelper.ANSI_RESET + p.getValueFromCriterion(game.getContext().getCurrentCriterion()));
            }
            if(game.getContext().getCurrentContextType().equals(LightContextType.CHOICE)){
                System.out.println(TerminalHelper.ANSI_CYAN + "Players involved are facing a choice:: " + TerminalHelper.ANSI_RESET + game.getContext().getCurrChoice());
                //TODO migliora oppure sfrutta visitor con metodo wait generico in LightCard
            }
        }
        FlightBoardTUI.draw(game.getFlightboard());

        //TODO ragionare se serve visitor o è comune a tutte la carte -> facciamo una stampa generica: flightboard + context + navi involved + stats (enginePower,...)
    }

    @Override
    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].equalsIgnoreCase("v")) { //Always possible to view the ship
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
        else if(ready && input.equalsIgnoreCase("next")){
            try{
                ready = false;
                client.effect(playerColor);
            } catch (IOException e) {
                displayException(e);
            }
        }
        else if(choiceNeeded){ //If there's a pending choice and I'm involved
            choiceNeeded = false;
            game.getContext().getCurrentCard().handleChoice(input);
        }
        else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command! Type V <color>. example: V red" + TerminalHelper.ANSI_RESET);
        }
    }

    @Override
    public TUIState getNextState() {
        switch(game.getState()){
            case RESOLVING_CARD -> {
                return new ResolvingCard(model,playerColor,client);
            }
            case FLIGHT -> {
                return new Flight(model,playerColor,client);
            }
            case VALIDATION -> {
                return new Validation(model,playerColor,client);
            }
            case ENDGAME -> {
                return new EndGame(model,playerColor,client);
            }
            default -> {
                throw new RuntimeException("Invalid state exception");
            }
        }
    }
}
