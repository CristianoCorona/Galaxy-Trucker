module it.polimi.ingsw.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens it.polimi.ingsw.app to javafx.fxml;
    exports it.polimi.ingsw.app;
}