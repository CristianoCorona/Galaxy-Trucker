package it.polimi.ingsw.app.server.model.game;

import it.polimi.ingsw.app.server.exceptions.CannotFlipHourglassExc;

public class HourGlass {
    private int remaning_flips;
    private int duration = 120; //2min

    public HourGlass(int remaning_flips){
        this.remaning_flips = remaning_flips;
    }

    public int getRemainingFlips(){
        return remaning_flips;
    }
    public void flipHourglass() throws CannotFlipHourglassExc{
        if(remaning_flips <= 0)
            throw new CannotFlipHourglassExc();
        remaning_flips--;
    }
}
