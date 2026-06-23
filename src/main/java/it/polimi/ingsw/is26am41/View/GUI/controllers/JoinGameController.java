package it.polimi.ingsw.is26am41.View.GUI.controllers;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import it.polimi.ingsw.is26am41.View.GUI.helpers.GameInfoCell;
import it.polimi.ingsw.is26am41.View.GUI.helpers.NicknameValidator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JoinGameController {

    @FXML private javafx.scene.image.ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private ComboBox<Totem> totemBox;
    @FXML private Button confirmButton;
    @FXML private Button refreshButton;
    @FXML private HBox listRow;
    @FXML private Region listSpacer;
    @FXML private ListView<GameInfo> gameListView;
    @FXML private Label noGamesLabel;
    @FXML private Label availableGamesLabel;

    private Stage stage;
    private GUIActionsHandler handler;
    @FXML private TextField nicknameField;
    @FXML private Label errorLabel;

    /**
     * Sets the stage used to display this screen.
     *
     * @param s application stage
     */
    public void setStage(Stage s) {
        this.stage = s;
    }

    /**
     * Sets the action handler used to forward user interactions.
     *
     * @param h GUI action handler
     */
    public void setHandler(GUIActionsHandler h) {
        this.handler = h;
    }


    /**
     * Updates the list of joinable games displayed to the user.
     *
     * @param games available games to display
     */
    public void setGames(ArrayList<GameInfo> games) {
        gameListView.getItems().clear();

        boolean hasGames = games != null && !games.isEmpty();

        noGamesLabel.setVisible(!hasGames);
        noGamesLabel.setManaged(!hasGames);
        gameListView.setVisible(hasGames);
        gameListView.setManaged(hasGames);
        nicknameField.setVisible(hasGames);
        nicknameField.setManaged(hasGames);
        totemBox.setVisible(hasGames);
        totemBox.setManaged(hasGames);
        availableGamesLabel.setVisible(hasGames);
        availableGamesLabel.setManaged(hasGames);

        // spaziatore nascosto se non ci sono giochi → il refresh resta centrato nell'HBox
        listSpacer.setVisible(hasGames);
        listSpacer.setManaged(hasGames);

        if (hasGames) {
            gameListView.getItems().addAll(games);
        }
    }

    /**
     * Initializes bindings, game list rendering, totem availability, and button feedback.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());

        gameListView.setCellFactory(lv -> new GameInfoCell());

        // Update available totems
        gameListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldGame, newGame) -> updateTotemBox(newGame)
        );

        javafx.beans.binding.BooleanBinding invalidNickname =
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> NicknameValidator.validate(nicknameField.getText().trim()) != null,
                        nicknameField.textProperty());

        confirmButton.disableProperty().bind(
                gameListView.getSelectionModel().selectedItemProperty().isNull()
                        .or(totemBox.valueProperty().isNull())
                        .or(invalidNickname));

        gameListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        confirmButton.setOnMousePressed(e -> {
            confirmButton.setScaleX(0.96);
            confirmButton.setScaleY(0.96);
            confirmButton.setTranslateY(3);
        });

        confirmButton.setOnMouseReleased(e -> {
            confirmButton.setScaleX(1);
            confirmButton.setScaleY(1);
            confirmButton.setTranslateY(0);
        });
    }

    /**
     * Updates the selectable totems according to the currently selected game.
     *
     * @param game selected game, or {@code null} when no game is selected
     */
    private void updateTotemBox(GameInfo game) {
        Totem previousSelection = totemBox.getValue();
        totemBox.getItems().clear();

        if (game == null) {
            totemBox.getItems().addAll(Totem.values());
            return;
        }

        Arrays.stream(Totem.values())
                .filter(t -> game.availableTotems().contains(t))
                .forEach(totemBox.getItems()::add);

        if (previousSelection != null && totemBox.getItems().contains(previousSelection)) {
            totemBox.setValue(previousSelection);
        }
    }

    /**
     * Sends a request to join the selected game using the selected totem and nickname.
     */
    @FXML
    private void onConfirm() {
        GameInfo selected = gameListView.getSelectionModel().getSelectedItem(); // selected game
        Totem totem = totemBox.getValue();  // selected totem
        if (selected == null || totem == null) return; // forse si può togliere

        String nickname = nicknameField.getText().trim();
        handler.setMyNickname(nickname);
        handler.setJoiningGameTotalPlayers(selected.finalPlayers());
        handler.handleJoinGame(nickname, selected.gameId(), totem);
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
    /**
     * Requests a refresh of the available game list.
     */
    @FXML
    private void onRefresh() {
        if (handler != null) handler.handleRefreshGames();
    }

    /**
     * Displays a validation or server error and focuses the nickname field.
     *
     * @param message error message to display
     */
    public void showError(String message) {
        System.out.println(">>> showError START errorLabel=" + errorLabel + " nicknameField=" + nicknameField);
        javafx.application.Platform.runLater(() -> {
            System.out.println(">>> showError dentro runLater");
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            nicknameField.selectAll();
            nicknameField.requestFocus();
        });
    }
}
