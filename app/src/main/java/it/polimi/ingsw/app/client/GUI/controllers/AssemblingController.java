package it.polimi.ingsw.app.client.GUI.controllers;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class AssemblingController extends View implements Initializable {

    @FXML private GridPane boardGrid;
    @FXML private VBox sideboardBox;
    @FXML private Button drawNextBtn, rotateLeftBtn, rotateRightBtn,
            placeBtn, toSideBtn, discardBtn, finishBtn;

    private LightGame game;
    private PlayerColor color;

    public AssemblingController(Client client, ModelUpdater model, PlayerColor color) {
        super(client, model);
        this.game  = model.getGame();
        this.color = color;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Wiring dei bottoni:
        drawNextBtn   .setOnAction(e -> {
            try {
                client.pickSecretComponent(color);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        rotateLeftBtn .setOnAction(e -> client.rotatePickedLeft());
        rotateRightBtn.setOnAction(e -> client.rotatePickedRight());
        placeBtn      .setOnAction(e -> handlePlace());
        toSideBtn     .setOnAction(e -> {
            try {
                client.componentToSideboard(color);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        discardBtn    .setOnAction(e -> {
            try {
                client.discartComponent(color);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        finishBtn     .setOnAction(e -> {
            try {
                client.placeRocket(color, /*pos*/0);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        // Costruisco la griglia: dimensione presa da LightGame, es. 9x9
        int rows = game.getPlayerFromColor(color).getShip().getGridRowLength();
        int cols = game.getPlayerFromColor(color).getShip().getGridColLength();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                // placeholder per ogni cella
                var placeholder = new ImageView();
                placeholder.setFitWidth(64);
                placeholder.setFitHeight(64);
                boardGrid.add(placeholder, c, r);
                GridPane.setHalignment(placeholder, HPos.CENTER);
            }
        }

        drawSideboard();
    }

    private void handlePlace() {
        var pick = game.getPlayerFromColor(color).getCurrentPick();
        if (pick != null) {
            // qui potresti aprire un small dialog per chiedere r,c, o assumere ultimi selezionati
            int lastRow = 0, lastCol = 0;
            try {
                client.weldComponent(color, lastRow, lastCol, pick.getOrientation());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void start_view() {
        Platform.runLater(() -> {
            drawBoard();
            drawSideboard();
        });
    }

    @Override
    public void display() {
        // viene chiamato ad ogni updateComponent o reportPickedComponent
        Platform.runLater(this::drawBoard);
    }

    private void drawBoard() {
        // Sovrascrivi le ImageView in boardGrid con l’immagine corretta del componente:
        List<LightComponent> comps = game.getSeen_components();
        for (var comp : comps) {
            int r = comp.getRow(), c = comp.getCol();
            ImageView iv = (ImageView)getNodeByRowColumnIndex(r, c, boardGrid);
           // iv.setImage(comp.getImage());  // assume LightComponent ha getImage()
           // iv.setRotate(comp.getOrientation().toDegrees());
        }
    }

    private void drawSideboard() {
        sideboardBox.getChildren().clear();
        ArrayList<Optional<LightComponent>> side = game.getPlayerFromColor(color).getShip().getSideboard();
        for (int i = 0; i < side.size(); i++) {
            Optional<LightComponent> comp = side.get(i);
           // ImageView iv = new ImageView(comp.getImage());
           // iv.setFitWidth(48); iv.setFitHeight(48);
            //sideboardBox.getChildren().add(iv);
            int idx = i;
            //iv.setOnMouseClicked(e -> client.pickSeenComponent(color, idx));
        }
    }

    // helper per recuperare un nodo dalla grid
    private javafx.scene.Node getNodeByRowColumnIndex(int row, int col, GridPane grid) {
        return grid.getChildren().stream()
                .filter(n -> GridPane.getRowIndex(n)==row && GridPane.getColumnIndex(n)==col)
                .findAny().orElse(null);
    }

    @Override public void displayException(Exception e) {
        // eredita il pop-up da LoginController o copia qui
       // super.displayException(e);
    }
    @Override public void waitState() { /* … */ }
    @Override public View advance() {
        // al cambio di stato crei il nuovo controller (es. ValidationController)
        return this;
    }
    @Override public void handleInput(String input) { /* non usato in GUI */ }
}
