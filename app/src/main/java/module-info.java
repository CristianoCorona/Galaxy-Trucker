module it.polimi.ingsw.app {
    requires javafx.controls;
    requires javafx.fxml;


    opens it.polimi.ingsw.app to javafx.fxml;
    exports it.polimi.ingsw.app;
}