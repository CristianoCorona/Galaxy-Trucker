package it.polimi.ingsw.app.GUI.models;

import it.polimi.ingsw.app.CLI_CLIENT.player.PlayerColor;
import javafx.beans.property.*;

public class LoginModel {
    private final StringProperty nickname = new SimpleStringProperty();
    private final ObjectProperty <PlayerColor> color = new SimpleObjectProperty<>();
    private final BooleanProperty createGame= new SimpleBooleanProperty(false);
    private final BooleanProperty intermediateFlight = new SimpleBooleanProperty(false);


    public StringProperty nicknameProperty() { return nickname; }
    public ObjectProperty<PlayerColor> colorProperty() { return color; }
    public BooleanProperty createGameProperty() { return createGame; }
    public BooleanProperty intermediateFlightProperty() { return intermediateFlight; }

    public boolean isValid() {
        String nick = nickname.get();
        return nick != null && !nick.isBlank() && nick.length() <= 15
                && color.get() != null ;
    }
}
