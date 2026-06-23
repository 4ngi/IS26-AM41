package it.polimi.ingsw.is26am41.View.GUI.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class ConnectionLostController {

    @FXML private StackPane connectionLostRoot;
    @FXML private ImageView bgImage;
    @FXML private Region topSpacer;
    @FXML private Region midSpacer;

    /**
     * Initializes responsive bindings for the connection-lost screen layout.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(connectionLostRoot.widthProperty());
        bgImage.fitHeightProperty().bind(connectionLostRoot.heightProperty());
        topSpacer.prefHeightProperty().bind(connectionLostRoot.heightProperty().multiply(0.20));
        midSpacer.prefHeightProperty().bind(connectionLostRoot.heightProperty().multiply(0.40));
    }

    /**
     * Closes the JavaFX application after the user confirms exit.
     */
    @FXML
    private void onExitClicked() {
        Platform.exit();
        System.exit(0);
    }
}