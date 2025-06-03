package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.player.LightShip;

import java.util.Optional;

public class ShipTUI {
    public static void drawShip(LightShip ship) {
        /*boolean[][] cons = {
                {false, false, false, true, false, false, false},
                {false, false, true, true, true, false, false},
                {false, true, true, true, true, true, false},
                {false, true, true, true, true, true, false},
                {false, true, true, false, true, true, false}
        };*/

        boolean[][] cons=ship.getConstraints();


        int rows = ship.getGridRowLength();
        int cols = ship.getGridColLength();
        for (int r = 0; r < rows; r++) {

            StringBuilder[] lines = new StringBuilder[6];
            for (int i = 0; i < 6; i++) lines[i] = new StringBuilder();

            for (int c = 0; c < cols; c++) {
                if (!cons[r][c]) {
                    // not valid
                    for (int i = 0; i < 6; i++) lines[i].append("      ");
                } else {
                    Optional<LightComponent> opt = ship.getComponent(r, c);
                    if (opt.isEmpty()) {
                        for (int i = 0; i < 6; i++) lines[i].append("[    ]");
                    } else {
                        // draw component
                        String[] comp = ComponentTUI.getAscii6(opt.get());
                        for (int i = 0; i < 6; i++) lines[i].append(comp[i]);
                    }
                }
                for (int i = 0; i < 6; i++) System.out.print(lines[i]);
            }
        }
    }
}
