package it.polimi.ingsw.app.server.exceptions;

public class WrongItemExc extends RuntimeException {
    public WrongItemExc() {
        super("You can't perform this action with the item you are holding");
    }
}
