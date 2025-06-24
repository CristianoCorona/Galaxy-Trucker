package it.polimi.ingsw.app.client.GUI.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.util.ResourceBundle;

public class AssemblingController implements Initializable  {
    @FXML private Circle playerColorCircle;
    @FXML private Label playerNameLabel;
    @FXML private ImageView shipBaseImage;
    @FXML private GridPane shipGrid;
    @FXML private Pane componentsLayer;
    @FXML private HBox deckContainer;
    @FXML private StackPane selectedComponentContainer;
    @FXML private ImageView selectedComponentImage;
    @FXML private ImageView savedComponent1;
    @FXML private ImageView savedComponent2;
    @FXML private ImageView flightBoardImage;
    @FXML private FlowPane discardedComponentsContainer;
    @FXML private StackPane dragLayer;
    @FXML private ImageView draggedComponent;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
