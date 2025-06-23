package it.polimi.ingsw.app.client.GUI.app;

import it.polimi.ingsw.app.client.GUI.controllers.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GUIApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {

        //FXML
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/LoginView.fxml"));        //todo guardare resource
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root , 800, 720);

        //controller
        LoginController ctrl = fxmlLoader.getController();
        //ctrl.init(client, stage);

        //CSS
        scene.getStylesheets().add(getClass().getResource("/views/gui-view.css").toExternalForm());    //todo guardare resource

        stage.setTitle("GALAXY TRUCKER");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public GUIApp() {
    }
}
