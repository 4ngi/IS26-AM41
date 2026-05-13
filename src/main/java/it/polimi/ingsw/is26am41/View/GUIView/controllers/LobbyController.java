package it.polimi.ingsw.is26am41.View.GUIView.controllers;

import it.polimi.ingsw.is26am41.View.GUIView.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class LobbyController {

    private Stage stage;
    private GUIActionsHandler handler;
    private String nickname;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setHandler(GUIActionsHandler handler) {
        this.handler = handler;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    @FXML
    private ListView<String> playersListView;

    @FXML
    private Label playersCountLabel;

    @FXML
    private Label roomCodeLabel;

    @FXML
    private Label connectionStatusLabel;

    @FXML
    private TextArea statusTextArea;

    @FXML
    private Button readyButton;

    @FXML
    private Button leaveButton;

    @FXML
    public void initialize() {
        playersListView.getItems().add("Player1");
        playersListView.getItems().add("Player2");

        readyButton.setOnAction(e -> {
            statusTextArea.appendText("\nYou are READY!");
        });

        leaveButton.setOnAction(e -> {
            statusTextArea.appendText("\nLeaving lobby...");
        });
    }
}
