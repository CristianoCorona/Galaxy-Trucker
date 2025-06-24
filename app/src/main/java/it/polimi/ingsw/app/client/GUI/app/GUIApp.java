package it.polimi.ingsw.app.client.GUI.app;

import it.polimi.ingsw.app.client.GUI.controllers.LoginController;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.rmi.client.RmiClient;
import it.polimi.ingsw.app.networking.rmi.client.VirtualServerRmi;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class GUIApp extends Application {



    @Override
    public void start(Stage stage) throws Exception {
        //FXML
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/app/fxml/LoginView.fxml"));
        Parent root = fxmlLoader.load();

        //controller
        LoginController ctrl = fxmlLoader.getController();


        //Client modelUpdater e Stage
        Client client = ClientHolder.get();
        ModelUpdater model = new ModelUpdater();
        ctrl.initContext(client, model, stage);

        client.setView(ctrl);
        client.setModelUpdater(model);

        ctrl.start_view();


        // lo faccio qua perchè non andava altrimenti
        root.setStyle(
                "-fx-background-image: url('"
                        + getClass().getResource("/it/polimi/ingsw/app/images/generic/background.png")
                        .toExternalForm()
                        + "');"
                        + "-fx-background-size: cover;"
                        + "-fx-background-position: center center;"
        );

        //Scene con css
        Scene scene = new Scene(root, 800,720);
        scene.getStylesheets().add(
                getClass().getResource("/it/polimi/ingsw/app/css/login.css")
                        .toExternalForm());
        stage.setScene(scene);
        stage.setTitle("GALAXY TRUCKER");
        stage.show();


    }

//    public static void main(String[] args) {
//        launch(args);
//    }

}
