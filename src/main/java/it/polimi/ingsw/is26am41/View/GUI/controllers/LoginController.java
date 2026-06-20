package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField nicknameField;
    @FXML private ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private Button newGameButton;
    @FXML private Button joinGameButton;
    @FXML private Label errorLabel;

    private Stage stage;
    private GUIActionsHandler handler;

    public void setStage(Stage s) { this.stage = s; }
    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    @FXML
    public void initialize() {
        // Binding dell'immagine alla dimensione del StackPane
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());

        Platform.runLater(() -> rootPane.requestFocus());
    }

    @FXML
    private void onCreateGame() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/is26am41/fxml/createGame.fxml"));
        Parent root = loader.load();
        CreateGameController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);

        stage.getScene().setRoot(root);
    }

    @FXML
    private void onJoinGame() throws IOException {
        handler.handleShowGames();
    }

    @FXML
    private void onLeaderboard() {
        handler.handleGetLeaderboard(2);
    }

    @FXML
    private void onRules() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/is26am41/fxml/rules.fxml"));
        Parent root = loader.load();
        RulesController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        stage.getScene().setRoot(root);
    }

}
