package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EndGameController {

    @FXML private ImageView bgImage;
    @FXML private StackPane rootPane;
    @FXML private VBox scoresContainer;

    @FXML
    public void initialize() {
        bgImage.fitWidthProperty().bind(rootPane.widthProperty());
        bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/endgamebackground.png");
        if (bg != null) bgImage.setImage(new Image(bg));
    }

    public void setResults(GameEndedEvent e) {
        // Ordina per PP desc, poi per food desc in caso di parità
        List<Map.Entry<String, Integer>> sorted = e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(entry ->
                                        e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()))
                .collect(Collectors.toList());

        scoresContainer.getChildren().clear();

        // Vincitore in grande
        if (!sorted.isEmpty()) {
            Map.Entry<String, Integer> winner = sorted.get(0);
            Label winnerLabel = new Label("🏆  " + winner.getKey());
            winnerLabel.getStyleClass().add("create-title");
            scoresContainer.getChildren().add(winnerLabel);
        }

        // Separatore
        javafx.scene.layout.Region sep = new javafx.scene.layout.Region();
        sep.setStyle("-fx-background-color: rgba(255,200,100,0.50); -fx-pref-height: 1;");
        sep.setMaxWidth(Double.MAX_VALUE);
        scoresContainer.getChildren().add(sep);

        // Classifica completa
        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            String food = String.valueOf(e.food().getOrDefault(entry.getKey(), 0));
            String text = (i + 1) + ".  " + entry.getKey()
                    + "     PP: " + entry.getValue()
                    + "     Food: " + food;
            Label row = new Label(text);
            row.setStyle(
                    "-fx-font-family: 'Playfair display';" +
                            "-fx-font-size: " + (i == 0 ? "28" : "22") + "px;" +
                            "-fx-text-fill: #fff2c4;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 5, 0.3, 0, 3);"
            );
            scoresContainer.getChildren().add(row);
        }
    }
}