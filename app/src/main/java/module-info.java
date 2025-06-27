module it.polimi.ingsw.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    requires com.fasterxml.jackson.databind;
    requires java.rmi;
    requires net.bytebuddy;

    opens it.polimi.ingsw.app to javafx.fxml;
    opens it.polimi.ingsw.app.server.model.components
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.server.model.components.connectors
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.server.model.cards
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.server.model.player
            to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.app.client.LightModel.component
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.client.LightModel.player
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.client.LightModel.card
            to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.app.networking
            to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.app.client.GUI.controllers to javafx.fxml;

    exports it.polimi.ingsw.app;
    exports it.polimi.ingsw.app.networking.rmi.client to java.rmi;
    exports it.polimi.ingsw.app.networking.rmi.server to java.rmi;
    exports it.polimi.ingsw.app.networking to com.fasterxml.jackson.databind;
    exports it.polimi.ingsw.app.client.GUI.app to javafx.graphics;
    exports it.polimi.ingsw.app.client.GUI.controllers to javafx.fxml;

}
