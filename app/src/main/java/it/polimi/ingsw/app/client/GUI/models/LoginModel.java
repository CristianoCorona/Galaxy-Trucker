package it.polimi.ingsw.app.client.GUI.models;

import javafx.beans.property.*;
import it.polimi.ingsw.app.server.model.player.PlayerColor;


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
