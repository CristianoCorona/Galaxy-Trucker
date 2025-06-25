package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.components.ComponentTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.exceptions.InvalidStateExc;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.List;

public class PreparingFlight extends TUIState {
    //private final Scanner scanner = new Scanner(System.in);
    private final PlayerColor playerColor;
    private final LightGame game;

    public PreparingFlight(ModelUpdater model, PlayerColor playerColor, Client client) {
        super(client,model);
        this.playerColor = playerColor;
        this.game = model.getGame();
    }

    @Override
    public void render(){
        clearScreen();
        printBanner("Preparing Flight");
        display();
    }

    @Override
    public void handleInput(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            System.out.println("> ");
            return;
        };
        switch (parts[0].toUpperCase()) {
            case "E" -> {
                if(parts.length != 4) {
                    System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
                    System.out.println("> ");
                    return;
                }
                int row = Integer.parseInt(parts[1]);
                int col = Integer.parseInt(parts[2]);
                int type;
                switch(parts[3]){
                    case "h" : type = Type.HUMAN.ordinal(); break;
                    case "p" : type = Type.PURPLE_ALIEN.ordinal(); break;
                    case "o" : type = Type.ORANGE_ALIEN.ordinal(); break;
                    default:System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);System.out.println("> "); return;
                }
                try {
                    client.addCrewmates(playerColor,row,col,type);
                }  catch (IOException e) {
                    displayException(e);
                }
            }
            case "V" -> {
                if (parts.length < 2) {
                    System.out.println("Invalid command! Type V <color>. example: V red");
                } else {
                    try {
                        PlayerColor color = PlayerColor.valueOf(parts[1].toUpperCase());
                        viewShip(game, color);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid color! Type V <color>. example: V red");
                    }
                }
            } default ->{
                System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
                System.out.println("> ");
            }
        }

    }

    @Override
    public void display() {
        LightPlayer myPlayer = game.getPlayerFromColor(playerColor);
        if(!myPlayer.getValidShip()){ //shipValid used as shipReady in this phase; at the end everyone will have shipValid set to true as it should be (they passed the validation stage)
            ShipTUI.drawShip(myPlayer.getShip());
            System.out.println(TerminalHelper.ANSI_MAGENTA + "You need to choose the crew that will travel in the following cabins: "+TerminalHelper.ANSI_RESET);
            List<LightComponent> cabins = myPlayer.getShip().getComponents_map().get("Cab");
            int count = 1;
            for (LightComponent c: cabins){
                if(c.getPrimaryInfo()==0) { //only empty cabins
                    System.out.println((count++) + ") ");
                    ComponentTUI.drawComponent(c);
                    System.out.println();
                    System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "(" + c.getRow() + "," + c.getCol() + ")\n");
                }
            }
            System.out.println("Choose wisely! Type \"E r c h/o/p\" to place:" );
            System.out.println("* h -> two Humans in cabin (r,c)");
            System.out.println("* o -> one Orange Alien in cabin (r,c)");
            System.out.println("* p -> one Purple Alien in cabin (r,c)");
        }
        else{
            System.out.println(TerminalHelper.ANSI_MAGENTA + "Wait for your fellas to choose the best crew for this adventure" + TerminalHelper.ANSI_RESET);
            System.out.println("  v color    -> view ship of color");
        }
    }

    @Override
    public TUIState getNextState() {
        if(game.getState().equals(State.PREPARING_FLIGHT))
            return this;
        if (game.getState().equals(State.FLIGHT))
            return new Flight(model,playerColor,client);
        throw new InvalidStateExc("Invalid state transition");
    }
}
