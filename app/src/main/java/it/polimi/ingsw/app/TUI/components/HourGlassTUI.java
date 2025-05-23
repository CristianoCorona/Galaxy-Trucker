package it.polimi.ingsw.app.TUI.components;

public class HourGlass {

    public static void draw(Hourglass timer) {
        int sec = timer.getRemainingSeconds();
        System.out.println("⏳ Time left: " + sec + "s");
    }

}
