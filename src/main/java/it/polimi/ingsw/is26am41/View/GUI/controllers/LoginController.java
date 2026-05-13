package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField nicknameField;
    @FXML private Button newGameButton;
    @FXML private Button joinGameButton;

    private Stage stage;
    private GUIActionsHandler handler;

    public void setStage(Stage s) { this.stage = s; }
    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    @FXML
    public void initialize() {
        newGameButton.disableProperty().bind(nicknameField.textProperty().isEmpty());
        joinGameButton.disableProperty().bind(nicknameField.textProperty().isEmpty());
    }

    @FXML
    private void onCreateGame() throws IOException {
        String nickname = nicknameField.getText().trim();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/is26am41/fxml/createGame.fxml"));
        Parent root = loader.load();
        CreateGameController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        controller.setNickname(nickname);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
    }

    @FXML
    private void onJoinGame() throws IOException {
        String nickname = nicknameField.getText().trim();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/is26am41/fxml/joinGame.fxml"));
        Parent root = loader.load();
        JoinGameController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        controller.setNickname(nickname);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
    }
}
