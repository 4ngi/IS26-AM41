package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import javafx.event.ActionEvent;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EndGameController {

    private Stage stage;
    private GUIActionsHandler handler;
    private String myNickname;
    private int numPlayers;

    public void setStage(Stage s) { this.stage = s; }
    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    @FXML private ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private VBox scoresContainer;
    @FXML private Label winnerLabel;
    @FXML private Label globalRankLabel;


    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/EndGameBackground.png");
        if (bg != null) bgImage.setImage(new Image(bg));
    }

    public void setResults(GameEndedEvent e) {
        this.numPlayers = e.scores().size();

        List<Map.Entry<String, Integer>> sorted = e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(
                                entry -> e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()
                        ))
                .toList();

        List<String> winners = e.winners();

        scoresContainer.getChildren().clear();

        if (winners.size() == 1) {
            winnerLabel.setText(winners.getFirst().toUpperCase());
        } else {
            winnerLabel.setText(
                    winners.stream()
                            .map(String::toUpperCase)
                            .collect(Collectors.joining("  &  "))
            );
        }

        Integer myGlobalRank = e.leaderboardPositions().get(myNickname);
        globalRankLabel.setText(myGlobalRank != null ? "#" + myGlobalRank : "-");

        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            String nickname = entry.getKey();

            boolean isWinner = winners.contains(nickname);
            boolean isMyRow = nickname.equals(myNickname);

            HBox row = new HBox(28);
            row.setAlignment(Pos.CENTER);
            row.getStyleClass().add("score-row");

            if (isMyRow) {
                row.getStyleClass().add("score-winner");
            }

            Label position = new Label(isWinner ? "🏆" : String.valueOf(i + 1));
            Label name = new Label(nickname);
            Label pp = new Label("PP: " + entry.getValue());
            Label food = new Label(
                    "Food: " + e.food().getOrDefault(nickname, 0)
            );

            position.getStyleClass().add("score-label");
            name.getStyleClass().add("score-label");
            pp.getStyleClass().add("score-label");
            food.getStyleClass().add("score-label");

            row.getChildren().addAll(position, name, pp, food);
            scoresContainer.getChildren().add(row);
        }
    }

    @FXML
    private void onViewLeaderboard() {
        if (handler != null) {
            handler.handleGetLeaderboard(numPlayers);
        }
    }

    @FXML
    private void onBackToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/it/polimi/ingsw/is26am41/fxml/login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setStage(stage);
            controller.setHandler(handler);
            stage.getScene().setRoot(root);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void setMyNickname(String myNickname) {
        this.myNickname = myNickname;
    }
}