package it.polimi.ingsw.app.TUI.components;

import it.polimi.ingsw.app.CLI_CLIENT.game.HourGlass;

public class HourGlassTUI {

    public static void draw(HourGlass time) {
        int sec = time.getRemainingSeconds();       //todo
        System.out.println("⏳ Time left: " + sec + "s");
    }

}
