package it.polimi.ingsw.app.client.TUI.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class InputHandler {
    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public String readLine() {
        try {
            return reader.readLine();
        } catch (Exception e) {
            return "";
        }
    }
}
