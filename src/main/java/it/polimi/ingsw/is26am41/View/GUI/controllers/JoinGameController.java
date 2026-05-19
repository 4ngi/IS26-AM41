package it.polimi.ingsw.is26am41.View.GUI.controllers;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class JoinGameController {

    @FXML
    private javafx.scene.image.ImageView bgImage;
    @FXML
    private StackPane rootPane;

    @FXML
    private TextField gameIdField;
    @FXML
    private ComboBox<Totem> totemBox;
    @FXML
    private Button confirmButton;

    private Stage stage;
    private GUIActionsHandler handler;
    private String nickname;

    public void setStage(Stage s) {
        this.stage = s;
    }

    public void setHandler(GUIActionsHandler h) {
        this.handler = h;
    }

    public void setNickname(String n) {
        this.nickname = n;
    }

    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        totemBox.getItems().addAll(Totem.values());
        confirmButton.disableProperty().bind(
                gameIdField.textProperty().isEmpty()
                        .or(totemBox.valueProperty().isNull())
        );
    }

    @FXML
    private void onConfirm() {
        try {
            int gameId = Integer.parseInt(gameIdField.getText().trim());
            handler.handleJoinGame(nickname, gameId, totemBox.getValue());
        } catch (NumberFormatException e) {
            gameIdField.setStyle("-fx-border-color: red;");
        }
    }

    @FXML
    private void onBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/is26am41/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        stage.setScene(new Scene(root));
        stage.setMaximized(true); // ← era "400, 280", ora massimizzato
    }
}
