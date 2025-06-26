package it.polimi.ingsw.app.server.model.game;

import it.polimi.ingsw.app.server.exceptions.CannotFlipHourglassExc;
import it.polimi.ingsw.app.server.exceptions.InvalidStateExc;
import it.polimi.ingsw.app.server.model.player.Player;

public class HourGlass implements Runnable{
    private Game game;
    private int remaining_flips;
    private int duration = 120; //2min
    private int remainingTime = duration;
    private Thread timerthread;
    private boolean timerEnded = false;

    public HourGlass(Game game, int remaining_flips){
        this.game = game;
        this.remaining_flips = remaining_flips;
    }


    public void start(){
        timerthread = new Thread(this);
        timerthread.start();
    }

    public boolean getTimerEnded(){ return timerEnded; }
    public int getRemainingTime() { return remainingTime; }
    public int getRemainingFlips(){
        return remaining_flips;
    }

    public void flipHourglass() throws CannotFlipHourglassExc{
        if(remainingTime != 0 || remaining_flips <= 0)
            throw new CannotFlipHourglassExc();
        timerthread.interrupt();
        remaining_flips--;
        remainingTime = duration;
        timerthread = new Thread(this);
        timerthread.start();
    }

    public void stop() {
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
            // Timer ended if remaining_flips != 0 then do nothing

            if (remaining_flips == 0) {
                // Timer ended if no flips available then change state and update

                int position;
                int count = 1;
                boolean placed;
                synchronized(game){
                    for (Player p : game.getActive_players()) {
                        p.setShipReady(true);
                        placed = false;
                        position = p.getRocket().getPosition();
                        if ( position == -1) {
                            while (!placed){
                                try {
                                    game.getFlightboard().placeRocket(count, p.getRocket());
                                    placed = true;
                                } catch (InvalidStateExc e) {
                                    // Do nothing
                                }
                                count ++;
                            }
                        }
                    }
                    game.curr_state.advanceAndStart(game);
                    timerEnded = true;
                }
            }
        } catch (InterruptedException e) { 
            // then probably interrupted beacause all ready but timer not ended
        }
    }
}
