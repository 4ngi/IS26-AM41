package it.polimi.ingsw.is26am41.View.GUIView;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class JavaFXApp extends Application {

    private static VirtualServer appServer;
    private static ClientModel appModel;
    private static GUIView view;

    public JavaFXApp() {
    } // costruttore vuoto richiesto da JavaFX

    public static void setServer(VirtualServer s) {
        appServer = s;
    }

    public static void setModel(ClientModel m) {
        appModel = m;
    }

    public static void setView(GUIView v) {
        view = v;
    }

    @Override
    public void start(Stage stage) throws Exception {
        if (appModel != null) {
            appModel.registerObserver(view);
        }

        stage.setTitle("MESOS");
        stage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        showLoginScreen(stage);
        stage.show();
    }

    private void showLoginScreen(Stage stage) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Welcome to MESOS!!!");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField nicknameField = new TextField();
        nicknameField.setPromptText("Insert your nickname!");
        nicknameField.setMaxWidth(250);

        Button newGameButton = new Button("Create Game");
        Button joinGameButton = new Button("Join Game");

        BooleanBinding baseEmpty = nicknameField.textProperty().isEmpty();
        newGameButton.disableProperty().bind(baseEmpty);
        joinGameButton.disableProperty().bind(baseEmpty);

        HBox buttonBox = new HBox(10, newGameButton, joinGameButton);
        buttonBox.setAlignment(Pos.CENTER);

        // dopo login vai alla schermata successiva
        newGameButton.setOnAction(e -> {
            String nickname = nicknameField.getText().trim();
            showCreateGameScreen(stage, nickname);
        });

        joinGameButton.setOnAction(e -> {
            String nickname = nicknameField.getText().trim();
            showJoinGameScreen(stage, nickname);
        });

        root.getChildren().addAll(titleLabel, nicknameField, buttonBox);
        stage.setScene(new Scene(root, 400, 280));
    }

    private void showCreateGameScreen(Stage stage, String nickname) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Label label = new Label("Quanti giocatori?");
        label.setStyle("-fx-font-size: 16px;");

        ComboBox<Integer> numPlayersBox = new ComboBox<>();
        numPlayersBox.getItems().addAll(2, 3, 4);
        numPlayersBox.setPromptText("Numero giocatori");

        ComboBox<Totem> totemBox = new ComboBox<>();
        totemBox.getItems().addAll(Totem.values());
        totemBox.setPromptText("Scegli totem");
        totemBox.setMaxWidth(250);

        Button confirmButton = new Button("Crea partita");
        Button backButton = new Button("Indietro");

        confirmButton.disableProperty().bind(
                numPlayersBox.valueProperty().isNull()
                        .or(totemBox.valueProperty().isNull())
        );

        confirmButton.setOnAction(e -> {
            int numPlayers = numPlayersBox.getValue();
            Totem totem = totemBox.getValue();
            view.handleCreateGame(nickname, numPlayers, totem);
        });

        backButton.setOnAction(e -> showLoginScreen(stage));

        HBox buttonBox = new HBox(10, backButton, confirmButton);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(label, numPlayersBox, totemBox, buttonBox);
        stage.setScene(new Scene(root, 400, 200));
    }

    private void showJoinGameScreen(Stage stage, String nickname) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Label label = new Label("Inserisci Game ID");
        label.setStyle("-fx-font-size: 16px;");

        TextField gameIdField = new TextField();
        gameIdField.setPromptText("Game ID");
        gameIdField.setMaxWidth(200);

        ComboBox<Totem> totemBox = new ComboBox<>();
        totemBox.getItems().addAll(Totem.values());
        totemBox.setPromptText("Scegli totem");
        totemBox.setMaxWidth(250);

        Button confirmButton = new Button("Unisciti");
        Button backButton = new Button("Indietro");

        confirmButton.disableProperty().bind(
                gameIdField.textProperty().isEmpty()
                        .or(totemBox.valueProperty().isNull()));

        confirmButton.setOnAction(e -> {
            try {
                int gameId = Integer.parseInt(gameIdField.getText().trim());
                Totem totem = totemBox.getValue();
                view.handleJoinGame(nickname, gameId, totem);
            } catch (NumberFormatException ex) {
                gameIdField.setStyle("-fx-border-color: red;");
            }
        });

        backButton.setOnAction(e -> showLoginScreen(stage));

        HBox buttonBox = new HBox(10, backButton, confirmButton);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(label, gameIdField, buttonBox);
        stage.setScene(new Scene(root, 400, 200));
    }
}