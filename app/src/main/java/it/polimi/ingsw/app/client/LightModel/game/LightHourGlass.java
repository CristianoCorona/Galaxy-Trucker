package it.polimi.ingsw.app.client.LightModel.game;

public class LightHourGlass {
    private int remaning_flips;
    private int duration=120;

    public LightHourGlass(int remaning_flips){
        this.remaning_flips = remaning_flips;
    }

    public int getRemainingFlips(){
        return remaning_flips;
    }

    //just flip, no need to implement logic
    public void flipHourglass()  {
        this.remaning_flips --;
    }
}
