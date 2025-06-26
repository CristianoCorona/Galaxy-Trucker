package it.polimi.ingsw.app.client.TUI.components;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightConnector;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.server.model.components.Orientation;

import java.util.List;

public class ComponentTUI {

    public static String[] getAscii6(LightComponent comp){
        //connectors
        LightConnector[] conn = comp.getConnector(); // [N, W, S, E]

        int offset = (4 - comp.getOrientation().ordinal()) % 4; //north offset
        char northSym = symbol(conn[offset], true);
        offset = (5 - comp.getOrientation().ordinal()) % 4; //west offset
        char westSym = symbol(conn[offset], false);
        offset = (6 - comp.getOrientation().ordinal()) % 4; //south offset
        char southSym = symbol(conn[offset], true);
        offset = (7 - comp.getOrientation().ordinal()) % 4; //east offset
        char eastSym = symbol(conn[offset], false);

        //matrix 6*6
        char[][] matrix = new char[6][6];
        for (int r = 0; r < 6; r++) {
            for(int c = 0; c < 6; c++){
                matrix[r][c] = ' ';
            }
        }

        //put connectors on the matrix
        matrix[0][3] = northSym ;
        matrix[3][0] = westSym;
        matrix[5][3] = southSym;
        matrix[3][5] = eastSym;



        Orientation or=comp.getOrientation();
        switch(or){
            case NORTH:
                matrix[0][4]='^';
                break;
            case WEST:
                matrix[4][0]='>';
                break;
            case SOUTH:
                matrix[5][4]='<';
                break;
            case EAST:
                matrix[4][5]='v';
                break;

        }

        //center area 4*4
        String[] centerLines = comp.toString().split("\n");
        for (int i = 0; i < Math.min(3, centerLines.length); i++) {
            String line = (centerLines[i] + "    ").substring(0, 4); // max 4 char
            for (int j = 0; j < 4; j++) {
                matrix[1 + i][1 + j] = line.charAt(j);
            }
        }


        String[] out = new String[6];
        for (int r = 0; r < 6; r++) {
            out[r] = String.format("%-6s", new String(matrix[r]));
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
            //System.out.print(" ");
        }
        System.out.println();
    }

    public static String[] drawEmptyComponent(){
        char[][] matrix = new char[6][6];
        for (int r = 0; r < 6; r++) {
            for(int c = 0; c < 6; c++){
                if(c==0 && r==0){
                    matrix[r][c] = '┌';
                }
                else if(c==0 && r==5){
                    matrix[r][c]= '└';
                }
                else if(c==5 && r==0){
                    matrix[r][c] = '┐';
                }else if(c==5 && r==5){
                    matrix[r][c] = '┘';
                }
                else if(c==0 || c==5 ){
                    matrix[r][c] = '|';
                }
                else if(r==0 || r==5){
                    matrix[r][c] = '-';
                }
                else{
                    matrix[r][c] = ' ';
                }
            }
        }
        //┌ ┐ └ ┘


        String[] out = new String[6];
        for (int r = 0; r < 6; r++) {
            out[r] = String.format("%-6s", new String(matrix[r]));
        }
        return out;
    }
}
