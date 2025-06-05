package it.polimi.ingsw.app.server.exceptions;

public class IllegalNicknameExc extends RuntimeException {
    public IllegalNicknameExc() {
        super("Invalid nickname");
    }
}
