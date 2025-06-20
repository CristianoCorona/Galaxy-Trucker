package it.polimi.ingsw.app.client.TUI.core;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;

public abstract class TUIState extends View {
    //static protected Scanner scanner = new Scanner(System.in);

    public TUIState(Client client) {
        super(client);
    }
    public TUIState(Client client, ModelUpdater model) {
        super(client,model);

    }
    // print current state
    public abstract void render();

    @Override
    public void start_view() {
        render();
    }

    @Override
    public void waitState(){ return;}

    @Override
    public View advance() { //TODO capire se si può gestire così anche la gui
        return getNextState();
    }

    @Override
    public void displayException(Exception e) {
        System.out.println(TerminalHelper.ANSI_RED +
                "Error: " + e.getMessage() +
                TerminalHelper.ANSI_RESET);
        System.out.println("Press Enter to retry...");
    }

    @Override
    public abstract void handleInput(String input);

    public abstract TUIState getNextState();


    protected void clearScreen() {
        //TODO:IntelliJ doesn't directly support terminal clearing; remove this section
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }

        //use ANSI instead
            System.out.print("\033[H\033[2J");
            System.out.flush();

    }

    protected void printBanner(String title) {
        System.out.println("╔══════════════════════════════════╗");
        System.out.printf("║ %-32s ║%n", title);
        System.out.println("╚══════════════════════════════════╝");
    }
}
