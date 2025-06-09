package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightConnector;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.client.LightModel.component.LightType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ComponentTUI {

    public static String[] getAscii6(LightComponent comp){
        //connectors
        LightConnector[] conn = comp.getConnector(); // [N, W, S, E]

        char northSym = symbol(conn[0], true);
        char westSym = symbol(conn[1], false);
        char southSym = symbol(conn[2], true);
        char eastSym = symbol(conn[3], false);

        //matrix 6*6
        char[][] matrix = new char[6][6];
        for (int r = 0; r < 6; r++) {
            for(int c = 0; c < 6; c++){
                matrix[r][c] = ' ';
            }
        }

        //put connectors on the matrix
        matrix[0][3] = northSym;
        matrix[3][0] = westSym;
        matrix[5][3] = southSym;
        matrix[3][5] = eastSym;

        //center area 4*4
        String name = comp.getComponentCode();
        name = (name + "   ").substring(0, 4);
        for(int i=0;i<4;i++) matrix[1][1+i] = name.charAt(i);

        String info = String.valueOf(comp.getPrimaryInfo());
        info = (info + "   ").substring(0, 4);
        for(int i=0;i<4;i++) matrix[2][1+i] = info.charAt(i);   //todo:watch after try view

        String crewMates = String.valueOf(comp.getType());
        crewMates = (crewMates + "   ").substring(0, 4);
        for (int i = 0; i < 4; i++) matrix[3][1 + i] = crewMates.charAt(i);

        ArrayList<Optional<LightGoodsType>> cargoHold = comp.getGoods();
        String extra = cargoHold.stream().filter(Optional::isPresent).map(opt -> opt.get().name().substring(0,1)).collect(Collectors.joining());
        extra=(extra + "   ").substring(0, 4);
        for (int i = 0; i < 4; i++) matrix[3][1 + i] = extra.charAt(i);

        //convert in string[]
        String[] out = new String[6];
        for (int r = 0; r < 6; r++) {
            out[r] = new String(matrix[r]);
        }
        return out;
    }
    //todo: to improve-> draw of data
    public static void drawComponent(LightComponent comp) {
        for (String line : getAscii6(comp)) {
            System.out.println(line);
        }
    }


    private static char symbol(LightConnector t, boolean vertical) {

        return switch (t) {
            case SMOOTH_SIDE -> vertical ? '─' : '│';
            case ONE_PIPE -> vertical ? '│' : '─';
            case TWO_PIPE -> vertical ? '║' : '═';
            case UNIVERSAL_PIPE -> '╬';
        };

    }

    //helper: draw list of components (need it in assembling phase)
    public static void drawList(List<LightComponent> list) {
        for (LightComponent c : list) {
            drawComponent(c);
            System.out.print(" ");
        }
        System.out.println();
    }
}
