package it.polimi.ingsw.is26am41.View.GUI.controllers;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class CreateGameController {

    @FXML private ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private ComboBox<Integer> numPlayersBox;
    @FXML private ComboBox<Totem> totemBox;
    @FXML private Button confirmButton;

    private Stage stage;
    private GUIActionsHandler handler;
    private String nickname;

    public void setStage(Stage s) { this.stage = s; }
    public void setHandler(GUIActionsHandler h) { this.handler = h; }
    public void setNickname(String n) { this.nickname = n; }

    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        numPlayersBox.getItems().addAll(2, 3, 4, 5);
        totemBox.getItems().addAll(Totem.values());
        confirmButton.disableProperty().bind(
                numPlayersBox.valueProperty().isNull()
                        .or(totemBox.valueProperty().isNull())
        );
    }

    @FXML
    private void onConfirm() throws IOException {
        handler.handleCreateGame(nickname, numPlayersBox.getValue(), totemBox.getValue());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/it/polimi/ingsw/is26am41/fxml/lobby.fxml")
        );

        Parent root = loader.load();

        LobbyController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        controller.setNickname(nickname);

        stage.setScene(new Scene(root));
        stage.setMaximized(true);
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
        stage.setMaximized(true);
    }
}
