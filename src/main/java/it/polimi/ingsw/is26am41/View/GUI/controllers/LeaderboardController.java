package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Model.Game.Events.LeaderboardEvent;
import javafx.geometry.Pos;

import java.time.format.DateTimeFormatter;
public class LeaderboardController {

    private Runnable backAction;

    @FXML private StackPane rootPane;
    @FXML private ImageView bgImage;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private VBox entriesContainer;
    @FXML private Button twoPlayersButton;
    @FXML private Button threePlayersButton;
    @FXML private Button fourPlayersButton;
    @FXML private Button fivePlayersButton;

    private GUIActionsHandler handler;
    private int currentNumPlayers;

    /**
     * Initializes the leaderboard view and configures its background image.
     */
    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());

        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/EndGameBackground.png"
        );

        if (bg != null) {
            bgImage.setImage(new Image(bg));
        }
    }

    /**
     * Sets the action executed when the user returns to the previous view.
     *
     * @param backAction action to execute when the back button is pressed
     */
    public void setBackAction(Runnable backAction) {
        this.backAction = backAction;
    }

    /**
     * Displays the leaderboard entries received for a specific number of players.
     *
     * @param e event containing the leaderboard data to display
     */
    public void setLeaderboard(LeaderboardEvent e) {
        currentNumPlayers = e.numPlayers();

        titleLabel.setText("LEADERBOARD");
        subtitleLabel.setText(currentNumPlayers + "-PLAYER GAMES");

        updateFilterButtons();

        entriesContainer.getChildren().clear();

        if (e.entries().isEmpty()) {
            Label emptyLabel = new Label("No completed games found.");
            emptyLabel.getStyleClass().add("score-label");
            entriesContainer.getChildren().add(emptyLabel);
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        for (int i = 0; i < e.entries().size(); i++) {
            LeaderboardEntry entry = e.entries().get(i);

            GridPane row = new GridPane();
            row.setAlignment(Pos.CENTER);
            row.setPrefWidth(620);
            row.setMaxWidth(620);
            row.getStyleClass().add("score-row");

            ColumnConstraints rankColumn = new ColumnConstraints(90);
            rankColumn.setHalignment(HPos.CENTER);

            ColumnConstraints nicknameColumn = new ColumnConstraints(235);
            nicknameColumn.setHalignment(HPos.CENTER);

            ColumnConstraints scoreColumn = new ColumnConstraints(120);
            scoreColumn.setHalignment(HPos.CENTER);

            ColumnConstraints dateColumn = new ColumnConstraints(175);
            dateColumn.setHalignment(HPos.CENTER);

            row.getColumnConstraints().addAll(
                    rankColumn,
                    nicknameColumn,
                    scoreColumn,
                    dateColumn
            );

            Label rank = new Label(String.valueOf(i + 1));
            rank.setMaxWidth(Double.MAX_VALUE);
            rank.setAlignment(Pos.CENTER);

            Label nickname = new Label(entry.nickname());
            nickname.setMaxWidth(Double.MAX_VALUE);
            nickname.setAlignment(Pos.CENTER);

            Label score = new Label(String.valueOf(entry.score()));
            score.setMaxWidth(Double.MAX_VALUE);
            score.setAlignment(Pos.CENTER);

            Label date = new Label(entry.playedOn().format(formatter));
            date.setMaxWidth(Double.MAX_VALUE);
            date.setAlignment(Pos.CENTER);

            rank.getStyleClass().add("score-label");
            nickname.getStyleClass().add("score-label");
            score.getStyleClass().add("score-label");
            date.getStyleClass().add("score-label");

            GridPane.setColumnIndex(rank, 0);
            GridPane.setColumnIndex(nickname, 1);
            GridPane.setColumnIndex(score, 2);
            GridPane.setColumnIndex(date, 3);

            row.getChildren().addAll(rank, nickname, score, date);
            entriesContainer.getChildren().add(row);
        }
    }

    /**
     * Sets the handler used to send leaderboard requests.
     *
     * @param handler GUI action handler associated with this controller
     */
    public void setHandler(GUIActionsHandler handler) {
        this.handler = handler;
    }

    /**
     * Requests the leaderboard for two-player games.
     */
    @FXML
    private void onTwoPlayers() {
        requestLeaderboard(2);
    }

    /**
     * Requests the leaderboard for three-player games.
     */
    @FXML
    private void onThreePlayers() {
        requestLeaderboard(3);
    }

    /**
     * Requests the leaderboard for four-player games.
     */
    @FXML
    private void onFourPlayers() {
        requestLeaderboard(4);
    }

    /**
     * Requests the leaderboard for five-player games.
     */
    @FXML
    private void onFivePlayers() {
        requestLeaderboard(5);
    }

    /**
     * Reloads the leaderboard for the currently selected player count.
     */
    @FXML
    private void onRefresh() {
        requestLeaderboard(currentNumPlayers);
    }

    /**
     * Sends a request for the leaderboard associated with the given player count.
     *
     * @param numPlayers number of players in the requested games
     */
    private void requestLeaderboard(int numPlayers) {
        if (handler != null) {
            handler.handleGetLeaderboard(numPlayers);
        }
    }

    /**
     * Updates the visual state of the player-count filter buttons.
     */
    private void updateFilterButtons() {
        setFilterActive(twoPlayersButton, currentNumPlayers == 2);
        setFilterActive(threePlayersButton, currentNumPlayers == 3);
        setFilterActive(fourPlayersButton, currentNumPlayers == 4);
        setFilterActive(fivePlayersButton, currentNumPlayers == 5);
    }

    /**
     * Applies or removes the active style from a filter button.
     *
     * @param button filter button to update
     * @param active whether the button represents the selected filter
     */
    private void setFilterActive(Button button, boolean active) {
        button.getStyleClass().remove("leaderboard-filter-active");

        if (active) {
            button.getStyleClass().add("leaderboard-filter-active");
        }
    }

    /**
     * Executes the configured action for returning to the previous view.
     */
    @FXML
    private void onBack() {
        if (backAction != null) {
            backAction.run();
        }
    }


}