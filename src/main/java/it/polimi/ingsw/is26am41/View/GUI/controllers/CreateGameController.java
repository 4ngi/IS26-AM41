package it.polimi.ingsw.is26am41.View.GUI.controllers;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import it.polimi.ingsw.is26am41.View.GUI.helpers.NicknameValidator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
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
    @FXML private TextField nicknameField;
    @FXML private Label errorLabel;

    private Stage stage;
    private GUIActionsHandler handler;

    /**
     * Sets the stage used to display this screen.
     *
     * @param s application stage
     */
    public void setStage(Stage s) { this.stage = s; }
    /**
     * Sets the action handler used to forward user interactions.
     *
     * @param h GUI action handler
     */
    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    /**
     * Initializes the form controls, validation bindings, and responsive background image.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        numPlayersBox.getItems().addAll(2, 3, 4, 5);
        totemBox.getItems().addAll(Totem.values());

        javafx.beans.binding.BooleanBinding invalidNickname =
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> NicknameValidator.validate(nicknameField.getText().trim()) != null,
                        nicknameField.textProperty());

        confirmButton.disableProperty().bind(
                numPlayersBox.valueProperty().isNull()
                        .or(totemBox.valueProperty().isNull())
                        .or(invalidNickname));

        errorLabel.visibleProperty().bind(invalidNickname
                .and(nicknameField.textProperty().isNotEmpty()));
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
    }

    /**
     * Creates a game using the selected options and opens the lobby screen.
     *
     * @throws IOException if the lobby FXML cannot be loaded
     */
    @FXML
    private void onConfirm() throws IOException {
        String nickname = nicknameField.getText().trim();
        handler.setMyNickname(nickname);
        handler.handleCreateGame(nickname, numPlayersBox.getValue(), totemBox.getValue());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/it/polimi/ingsw/is26am41/fxml/lobby.fxml")
        );

        Parent root = loader.load();

        LobbyController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        controller.setNickname(nickname);

        stage.getScene().setRoot(root);
    }

    /**
     * Returns to the login screen.
     *
     * @throws IOException if the login FXML cannot be loaded
     */
    @FXML
    private void onBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/is26am41/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        stage.getScene().setRoot(root);
    }
}
