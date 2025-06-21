package it.polimi.ingsw.app.client.TUI.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TerminalHelper {
    public static final String ANSI_RESET  = "\u001B[0m";
    public static final String ANSI_BLACK  = "\u001B[40m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";
    public static final String ANSI_CYAN   = "\u001B[36m";
    public static final String ANSI_GREEN  = "\u001B[32m";
    public static final String ANSI_RED    = "\u001B[31m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE   = "\u001B[34m";
    public static final String ANSI_MAGENTA= "\u001B[35m";

    // move cursor at col x, row y
    public static void moveCursor(int x, int y) {
        System.out.printf("\033[%d;%dH", y, x);
    }

    // draw ASCII box, dimension w×h at (x,y)
    public static void drawBox(int x, int y, int width, int height) {
        String tl = "╔", tr = "╗", bl = "╚", br = "╝", h = "═", v = "║";

        moveCursor(x, y);
        System.out.print(tl + h.repeat(width - 2) + tr);
        for (int i = 1; i < height - 1; i++) {
            moveCursor(x, y + i);
            System.out.print(v);
            moveCursor(x + width - 1, y + i);
            System.out.print(v);
        }
        moveCursor(x, y + height - 1);
        System.out.print(bl + h.repeat(width - 2) + br);
    }

    public static int getTerminalWidth() {
        try {
            String[] cmd = {"/bin/sh","-c","tput cols 2> /dev/tty"};
            var p = Runtime.getRuntime().exec(cmd);
            var br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            return Integer.parseInt(br.readLine());
        } catch (Exception e) {
            return 80;
        }
    }

    public static int getTerminalHeight() {
        try {
            String[] cmd = {"/bin/sh","-c","tput lines 2> /dev/tty"};
            var p = Runtime.getRuntime().exec(cmd);
            var br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            return Integer.parseInt(br.readLine());
        } catch (Exception e) {
            return 24;
        }
    }
}
