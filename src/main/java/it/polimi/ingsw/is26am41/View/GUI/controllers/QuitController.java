package it.polimi.ingsw.is26am41.View.GUI.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class QuitController {

    @FXML private StackPane quitRoot;
    @FXML private ImageView bgImage;
    @FXML private Label quitMessage1;
    @FXML private Label quitMessage2;
    @FXML private Region topSpacer;
    @FXML private Region midSpacer;
    private Runnable onBackToHome;

    /**
     * Sets the action executed when the user returns to the home view.
     *
     * @param onBackToHome action to execute when the main button is pressed
     */
    public void setBackToHomeAction(Runnable onBackToHome) {
        this.onBackToHome = onBackToHome;
    }

    /**
     * Sets the messages displayed in the quit view.
     *
     * @param msg1 first message to display
     * @param msg2 second message to display
     */
    public void setMessage(String msg1, String msg2) {
        if (quitMessage1 != null) quitMessage1.setText(msg1);
        if (quitMessage2 != null) quitMessage2.setText(msg2);
    }

    /**
     * Initializes the quit view and binds its responsive layout properties.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(quitRoot.widthProperty());
        bgImage.fitHeightProperty().bind(quitRoot.heightProperty());
        topSpacer.prefHeightProperty().bind(quitRoot.heightProperty().multiply(0.32));
        midSpacer.prefHeightProperty().bind(quitRoot.heightProperty().multiply(0.15));
    }

    /**
     * Executes the configured action for returning to the home view.
     */
    @FXML
    private void onBeginNewJourneyClicked() {
        if (onBackToHome != null) {
            onBackToHome.run();
        }
    }
}