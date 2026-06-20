package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class QuitController {

    @FXML private StackPane quitRoot;
    @FXML private ImageView bgImage;
    @FXML private Label quitMessage;
    @FXML private Region topSpacer;

    private GUIActionsHandler handler;

    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    public void setMessage(String msg) {
        if (quitMessage != null) quitMessage.setText(msg);
    }

    @FXML
    public void initialize() {
        System.out.println(">>> QuitController.initialize CHIAMATO");
        bgImage.fitWidthProperty().bind(quitRoot.widthProperty());
        bgImage.fitHeightProperty().bind(quitRoot.heightProperty());
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/QuitBackground.png");
        System.out.println(">>> quit bg stream = " + bg);   // null = path sbagliato
        if (bg != null) bgImage.setImage(new Image(bg));
        topSpacer.prefHeightProperty().bind(quitRoot.heightProperty().multiply(0.45));
    }
    @FXML
    private void onBackClicked() {
        if (handler != null) handler.handleShowGames();
    }
}