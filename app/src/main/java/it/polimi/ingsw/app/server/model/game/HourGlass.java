package it.polimi.ingsw.app.server.model.game;

import it.polimi.ingsw.app.server.exceptions.CannotFlipHourglassExc;

public class HourGlass implements Runnable{
    private int remaning_flips;
    private int duration = 120; //2min
    private Thread timerthread;

    public HourGlass(int remaning_flips){
        this.remaning_flips = remaning_flips;
    }

    public void start(){
        timerthread = new Thread(this);
        timerthread.start();
    }

    public int getRemainingFlips(){
        return remaning_flips;
    }

    public void flipHourglass() throws CannotFlipHourglassExc{
        //chek remaining time -> must be 0 to flip
        if(remaning_flips <= 0)
            throw new CannotFlipHourglassExc();
        timerthread.interrupt();
        remaning_flips--;
        timerthread.start();
    }

    public void run(){
        try {
            // timer logic
            int slept = 0;
            while (slept < duration) {
                Thread.sleep(1000);
                slept++;
            }

            // timer ended if no flips available then change state and update

        } catch (InterruptedException e) { // do i need it?

        }
    }
}
