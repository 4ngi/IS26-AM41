package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class GUIView extends ViewInterface implements GUIActionsHandler{

    private static VirtualServer server;
    private static ClientModel model;

    public static void setServer(VirtualServer s) {
        server = s;
    }
    public static void setModel(ClientModel m) {
        model = m;
    }

    public GUIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {
        GUIView.setServer(server);
        GUIView.setModel(model);
        JavaFXApp.setView(this);
        Application.launch(JavaFXApp.class);
    }

    @Override
    public void handleNewGame(String nickname, int numPlayers, Totem totem) {

    }

    @Override
    public void handleJoinGame(String nickname, int gameId, Totem totem) {

    }


    // ── Classe interna che estende Application ──────────────────
    public static class JavaFXApp extends Application {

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

            ComboBox<Totem> totemBox = new ComboBox<>();
            totemBox.getItems().addAll(Totem.values());
            totemBox.setPromptText("Scegli totem");
            totemBox.setMaxWidth(250);

            Button newGameButton = new Button("Create Game");
            Button joinGameButton = new Button("Join Game");

            BooleanBinding baseEmpty = nicknameField.textProperty().isEmpty()
                    .or(totemBox.valueProperty().isNull());
            newGameButton.disableProperty().bind(baseEmpty);
            joinGameButton.disableProperty().bind(baseEmpty);

            HBox buttonBox = new HBox(10, newGameButton, joinGameButton);
            buttonBox.setAlignment(Pos.CENTER);

            // dopo login vai alla schermata successiva
            newGameButton.setOnAction(e -> {
                String nickname = nicknameField.getText().trim();
                Totem totem = totemBox.getValue();
                showCreateGameScreen(stage, nickname, totem);
            });

            joinGameButton.setOnAction(e -> {
                String nickname = nicknameField.getText().trim();
                Totem totem = totemBox.getValue();
                showJoinGameScreen(stage, nickname, totem);
            });

            root.getChildren().addAll(titleLabel, nicknameField, totemBox, buttonBox);
            stage.setScene(new Scene(root, 400, 280));
        }

        private void showCreateGameScreen(Stage stage, String nickname, Totem totem) {
            VBox root = new VBox(15);
            root.setPadding(new Insets(30));
            root.setAlignment(Pos.CENTER);

            Label label = new Label("Quanti giocatori?");
            label.setStyle("-fx-font-size: 16px;");

            ComboBox<Integer> numPlayersBox = new ComboBox<>();
            numPlayersBox.getItems().addAll(2, 3, 4);
            numPlayersBox.setPromptText("Numero giocatori");

            Button confirmButton = new Button("Crea partita");
            Button backButton = new Button("Indietro");

            confirmButton.disableProperty().bind(numPlayersBox.valueProperty().isNull());

            confirmButton.setOnAction(e -> {
                int numPlayers = numPlayersBox.getValue();
                view.handleNewGame(nickname, numPlayers, totem);
            });

            backButton.setOnAction(e -> showLoginScreen(stage));

            HBox buttonBox = new HBox(10, backButton, confirmButton);
            buttonBox.setAlignment(Pos.CENTER);

            root.getChildren().addAll(label, numPlayersBox, buttonBox);
            stage.setScene(new Scene(root, 400, 200));
        }

        private void showJoinGameScreen(Stage stage, String nickname, Totem totem) {
            VBox root = new VBox(15);
            root.setPadding(new Insets(30));
            root.setAlignment(Pos.CENTER);

            Label label = new Label("Inserisci Game ID");
            label.setStyle("-fx-font-size: 16px;");

            TextField gameIdField = new TextField();
            gameIdField.setPromptText("Game ID");
            gameIdField.setMaxWidth(200);

            Button confirmButton = new Button("Unisciti");
            Button backButton = new Button("Indietro");

            confirmButton.disableProperty().bind(gameIdField.textProperty().isEmpty());

            confirmButton.setOnAction(e -> {
                try {
                    int gameId = Integer.parseInt(gameIdField.getText().trim());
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

    @Override
    public void onError(GameException e) {
        System.out.println(e.getMessage());
    }

    @Override
    public void showDelta(GameCreatedEvent e) {

    }

    @Override
    public void showDelta(PlayerJoinedEvent e) {

    }

    @Override
    public void showDelta(GameStartedEvent e) {

    }

    @Override
    public void showDelta(TotemPlacedEvent e) {

    }

    @Override
    public void showDelta(CardPickedEvent e) {

    }

    @Override
    public void showDelta(FoodBonusPickedEvent e) {

    }

    @Override
    public void showDelta(TurnChangedEvent e) {

    }

    @Override
    public void showDelta(GameEndedEvent e) {

    }

    @Override
    public void showDelta(EndOfTurnEvent e) {

    }

    @Override
    public void showDelta(RowsUpdatedEvent e) {

    }

    //events
    @Override
    public void showDelta(HuntResolvedEvent e) {

    }

    @Override
    public void showDelta(SustenanceResolvedEvent e) {

    }

    @Override
    public void showDelta(CavePaintingResolvedEvent e) {

    }

    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {

    }

    @Override
    public void showBoard( ClientCardRow upperRow, ClientCardRow lowerRow,
                           List<ClientTurnOrderSlot> turnOrderTile, List<ClientOfferTile> offerTrack,
                           Era currentEra, int currentRound, String currentPlayer,
                           List<ClientPlayer> players) {

    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {

    }

    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {

    }
}
