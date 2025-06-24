package it.polimi.ingsw.app.client.LightModel.game;

public class LightHourGlass implements Runnable{ //local timer for displaying purposes
    private int remaining_flips;
    private int duration=120;
    private int remainingTime=120;
    private Thread timerthread;

    public LightHourGlass(int remaning_flips){
        this.remaining_flips = remaning_flips;
    }

    public void start(){
        timerthread = new Thread(this);
        timerthread.start();
    }

    public int getRemainingFlips(){
        return remaining_flips;
    }
    public int getRemainingTime(){
        return remainingTime;
    }
    public void flipHourglass()  {
        timerthread.interrupt();
        this.remaining_flips --;
        remainingTime = duration;
        timerthread = new Thread(this);
        timerthread.start();
    }
    public void stop(){
        timerthread.interrupt();
    }

    public void run(){
        try {
            // timer logic
            int slept = 0;
            while (slept < duration) {
                Thread.sleep(1000);
                slept++;
                remainingTime = duration - slept;
            }
        } catch (InterruptedException e) { 
            // then probably interrupted beacause all ready but timer not ended
        }
    }
}
