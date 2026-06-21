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

    public void setBackToHomeAction(Runnable onBackToHome) {
        this.onBackToHome = onBackToHome;
    }

    public void setMessage(String msg1, String msg2) {
        if (quitMessage1 != null) quitMessage1.setText(msg1);
        if (quitMessage2 != null) quitMessage2.setText(msg2);
    }

    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(quitRoot.widthProperty());
        bgImage.fitHeightProperty().bind(quitRoot.heightProperty());
        topSpacer.prefHeightProperty().bind(quitRoot.heightProperty().multiply(0.32));
        midSpacer.prefHeightProperty().bind(quitRoot.heightProperty().multiply(0.15));
    }

    @FXML
    private void onBeginNewJourneyClicked() {
        if (onBackToHome != null) {
            onBackToHome.run();
        }
    }
}