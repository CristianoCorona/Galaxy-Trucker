package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.card.LightCard;

public class CardTUI {

    public static String[] getAsciiBox(LightCard card) {

        String[] lines = card.toString().split("\n");

        // max width
        int maxLen = 0;
        for (String line : lines) {
            maxLen = Math.max(maxLen, line.length());
        }

        String border = "+" + "-".repeat(maxLen + 2) + "+";

        //create box
        String[] result = new String[lines.length + 2];
        result[0] = border;
        for (int i = 0; i < lines.length; i++) {
            String content = lines[i];
            result[i + 1] = "| " + content + " ".repeat(maxLen - content.length()) + " |";
        }
        result[result.length - 1] = border;

        return result;
    }

    public static void drawCard(LightCard card) {
        for (String line : getAsciiBox(card)) {
            System.out.println(line);
        }
    }
}
