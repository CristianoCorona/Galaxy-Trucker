package it.polimi.ingsw.app.server.exceptions;

public class NoMoreToKillExc extends Exception{
    public NoMoreToKillExc(){
        super("Not enough to kill");
    }
}
