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

        //segment size
        int seg = (n + 2)/3;
        //max width
        int width = seg +2 * (seg/2);

        //1)matrix
        char[][] out = new char[4][width];
        for (int r = 0; r < 4; r++)
            for (int c = 0; c < width; c++)
                out[r][c] = ' ';

        //2)print track rows
        int indent = seg/2;
        //first row
        for(int i=0;i<seg && i<n ; i++){
            String s = slotString(track.get(i));
            writeAt(out,0,indent+i*3,s);
        }
        //Second
        for (int i = 0; i < seg && 2*seg + i < n; i++) {
            String s = slotString(track.get(2*seg + i));
            writeAt(out, 2, indent + i*3, s);
        }
        //caret (starting slots)
        int []starts = fb.getStartingSlots();
        for(int slot=1;slot<starts.length;slot++){
            int idx = starts[slot-1];
            int row,col;
            if(idx<seg){
                row=0;
                col=indent+idx*3 +1;
            }else if (idx<2*seg){
                row=1;
                col=(idx-seg)*3+1;
            }else{
                row=2;
                col=indent+(idx-2*seg)*3+1;
            }
            out[row][col]='*';
        }

        //print matrix
        for (int r = 0; r < 4; r++) {
            System.out.println((new String(out[r])));
        }
    }

    //helper
    private static String slotString(Optional<LightRocket> opt) {
        if (opt.isPresent()) {
            PlayerColor col = opt.get().getColor();
            return "[" + col.name().charAt(0) + "]";
        }
        return "[ ]";
    }
    //helper
    private static void writeAt(char[][] out, int r, int c, String s) {
        for (int i = 0; i < 3 && c + i < out[r].length; i++) {
            out[r][c+i] = s.charAt(i);
        }
    }
}
