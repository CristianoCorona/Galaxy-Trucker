package it.polimi.ingsw.app.client.TUI.core;

public abstract class TUIState {
    // print current state
    public abstract void render();

    public abstract void handleInput(String input);

    public abstract TUIState getNextState();

    protected void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    protected void printBanner(String title) {
        System.out.println("╔══════════════════════════════════╗");
        System.out.printf("║ %-32s ║%n", title);
        System.out.println("╚══════════════════════════════════╝");
    }
}
