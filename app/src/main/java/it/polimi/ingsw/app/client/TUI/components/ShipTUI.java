package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.player.LightShip;

import java.util.Optional;

public class ShipTUI {
    public static void drawShip(LightShip ship) {

        boolean[][] cons=ship.getConstraints();


        int rows = ship.getGridColLength(); //importante: lasciare così!
        int cols = ship.getGridRowLength();
        for (int r = 0; r < rows; r++) {

            StringBuilder[] lines = new StringBuilder[6];
            for (int i = 0; i < 6; i++) lines[i] = new StringBuilder();

            for (int c = 0; c < cols; c++) {
                if (!cons[r][c]) {
                    // not valid
                    //for (int i = 0; i < 6; i++) lines[i].append("      ");
                    lines[1].append("      ");
                } else {
                    Optional<LightComponent> opt = ship.getComponent(r, c);
                    if (opt.isEmpty()) {
                        //for (int i = 0; i < 6; i++) lines[i].append("[    ]");
                        //TODO componentTUI.dispEmptyComponent();
                        lines[1].append("[    ]");
                    } else {
                        // draw component
                        String[] comp = ComponentTUI.getAscii6(opt.get());
                        for (int i = 0; i < 6; i++) lines[i].append(comp[i]);
                    }
                }
            }
            for (int i = 0; i < 6; i++) System.out.println(lines[i]);
        }
    }
}
