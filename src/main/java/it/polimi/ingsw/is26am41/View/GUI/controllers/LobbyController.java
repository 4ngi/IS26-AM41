package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class LobbyController {

    @FXML private ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private Label waitingLabel;
    @FXML private VBox playersContainer;

    private Stage stage;
    private GUIActionsHandler handler;
    private String nickname;
    private int numPlayers;

    /**
     * Sets the stage used to display the lobby view.
     *
     * @param s application stage associated with this controller
     */
    public void setStage(Stage s)          { this.stage = s; }
    /**
     * Sets the handler used to forward user actions.
     *
     * @param h GUI action handler associated with this controller
     */
    public void setHandler(GUIActionsHandler h) { this.handler = h; }
    /**
     * Sets the nickname of the local player.
     *
     * @param n local player's nickname
     */
    public void setNickname(String n)      { this.nickname = n; }
    /**
     * Sets the total number of players expected in the lobby.
     *
     * @param n expected number of players
     */
    public void setNumPlayers(int n)       { this.numPlayers = n; }

    /**
     * Initializes the lobby view and configures its background image.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/Background1.png");
        if (bg != null) bgImage.setImage(new Image(bg));

        waitingLabel.setText("Waiting for players...");
    }


    /**
     * Updates the displayed lobby information using the current player list.
     *
     * @param nicknames nicknames of the players currently in the lobby
     * @param totems totems assigned to the players currently in the lobby
     * @param total total number of players required to start the game
     */
    public void updatePlayers(List<String> nicknames, List<Totem> totems, int total) {
//        System.out.println("updatePlayers: " + nicknames + " total=" + total);
//        System.out.println("playersContainer is null? " + (playersContainer == null));

        Platform.runLater(() -> {
            playersContainer.getChildren().clear();
//            System.out.println("children after clear: " + playersContainer.getChildren().size());

            for (int i = 0; i < nicknames.size(); i++) {
                String nick = nicknames.get(i);
                if (!nick.equals(this.nickname)) continue;   // ← mostra solo il proprio nome
                Totem totem = i < totems.size() ? totems.get(i) : null;

                HBox row = new HBox(16);
                row.setAlignment(javafx.geometry.Pos.CENTER);

                // Totem color dot
                if (totem != null) {
                    javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(10);
                    dot.setFill(totemFXColor(totem));
                    row.getChildren().add(dot);
                }

                Label nameLabel = new Label(nick);
                nameLabel.getStyleClass().add("lobby-player-label");
                row.getChildren().add(nameLabel);
                playersContainer.getChildren().add(row);
            }
//            System.out.println("children after loop: " + playersContainer.getChildren().size());

            int missing = total - nicknames.size();
            waitingLabel.setText(missing > 0
                    ? "Waiting for " + missing + " more player" + (missing > 1 ? "s" : "") + "..."
                    : "Starting game...");
        });
    }

    /**
     * Leaves the lobby and returns to the login view.
     *
     * @throws IOException if the login view cannot be loaded
     */
    @FXML
    private void onBack() throws IOException {
        System.out.println("onBack called");
        System.out.println("stage: " + stage);
        System.out.println("handler: " + handler);
        System.out.println("nickname: " + nickname);

        handler.handleQuit();

        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/is26am41/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        stage.getScene().setRoot(root);
    }

    /**
     * Converts a game totem into its corresponding JavaFX color.
     *
     * @param totem game totem to convert
     * @return JavaFX color associated with the specified totem
     */
    private javafx.scene.paint.Color totemFXColor(Totem totem) {
        return switch (totem) {
            case RED    -> javafx.scene.paint.Color.rgb(200, 60, 60);
            case BLUE   -> javafx.scene.paint.Color.rgb(50, 90, 200);
            case YELLOW -> javafx.scene.paint.Color.rgb(200, 170, 40);
            case WHITE  -> javafx.scene.paint.Color.rgb(220, 220, 220);
            case PURPLE -> javafx.scene.paint.Color.rgb(140, 50, 190);
            default     -> javafx.scene.paint.Color.rgb(180, 80, 80);
        };
    }
}