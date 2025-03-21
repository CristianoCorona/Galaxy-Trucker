package it.polimi.ingsw.app.server.exceptions;

public class MethodNotFoundExc extends Exception{
    public MethodNotFoundExc(){
        super("This class does not implement this method");
    }
}
