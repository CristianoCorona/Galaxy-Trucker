package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.LightFlightBoard;
import it.polimi.ingsw.app.client.LightModel.player.LightRocket;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.List;
import java.util.Optional;

public class FlightBoardTUI {


    public static void draw(LightFlightBoard fb) {
        int n = fb.getTracksize();
        List<Optional<LightRocket>> track = fb.getBoard_track();
        int width = 0;
        int height = 0;
        if (fb.getTracksize() == 24){
            width = 9;
            height = 4;
        }else if(fb.getTracksize() == 18){
            width = 7;
            height = 3;
        }


        char[][] out = new char[height][width * 3];
        for (int r = 0; r < height; r++)
            for (int c = 0; c < width * 3; c++)
                out[r][c] = ' ';

        int idx = 0;

        //top row
        for (int c = 0; c < width && idx < n; c++) {
            writeAt(out, 0, c, slotString(track.get(idx++)));
        }
        //right column
        for (int r = 1; r < height - 1 && idx < n; r++) {
            writeAt(out, r, width - 1, slotString(track.get(idx++)));
        }
        // bottom row
        for (int c = width - 1; c >= 0 && idx < n; c--) {
            writeAt(out, height - 1, c, slotString(track.get(idx++)));
        }
        // left column
        for (int r = height - 2; r > 0 && idx < n; r--) {
            writeAt(out, r, 0, slotString(track.get(idx++)));
        }
        for (int r = 0; r < height; r++) {
            System.out.println(new String(out[r]));
        }
    }

    private static String slotString(Optional<LightRocket> opt) {
        if (opt.isPresent()) {
            PlayerColor col = opt.get().getColor();
            return "[" + col.name().charAt(0) + "]";
        }
        return "[ ]";
    }

    private static void writeAt(char[][] out, int r, int c, String s) {
        int base = c * 3;
        for (int i = 0; i < 3 && base + i < out[r].length; i++) {
            out[r][base + i] = s.charAt(i);
        }
    }

}
