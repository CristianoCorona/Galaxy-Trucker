package it.polimi.ingsw.app.server.exceptions;

public class MethodNotFoundExc extends RuntimeException{
    public MethodNotFoundExc(){
        super("This class does not implement this method");
    }
}
