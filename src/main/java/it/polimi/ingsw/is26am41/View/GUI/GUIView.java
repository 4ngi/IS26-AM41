package it.polimi.ingsw.is26am41.View.GUI;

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
import it.polimi.ingsw.is26am41.View.GUI.controllers.*;
import it.polimi.ingsw.is26am41.View.ViewInterface;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GUIView extends ViewInterface implements GUIActionsHandler {

    private static VirtualServer server;
    private static ClientModel model;
    private BoardController boardController;
    private LobbyController lobbyController;
    private JoinGameController joinGameController;
    private String myNickname;

    private Parent leaderboardRoot;
    private Parent leaderboardPreviousRoot;
    private LeaderboardController leaderboardController;

    private final List<String> lobbyNicknames = new ArrayList<>();
    private final List<Totem> lobbyTotems = new ArrayList<>();
    private int lobbyTotalPlayers = 0;

    private volatile boolean isQuitting = false;
    private volatile boolean isGameEnded = false;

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
    public void setMyNickname(String nickname) {
        this.myNickname = nickname;
        if (boardController != null) boardController.setMyNickname(nickname);
    }

    @Override
    public void run() {
        GUIView.setServer(server);
        GUIView.setModel(model);
        JavaFXApp.setView(this);
        Application.launch(JavaFXApp.class);
    }

    @Override
    public void handleQuit() {
        isQuitting = true;
        try {
            client.quitGame();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleGetLeaderboard(int numPlayers) {
        try {
            client.getLeaderboard(numPlayers);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleCreateGame(String nickname, int numPlayers, Totem totem) {
        try {
            client.createGame(numPlayers, nickname, totem);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleJoinGame(String nickname, int gameId, Totem totem) {
        try {
            client.joinGame(gameId, nickname, totem);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handlePlaceTotem(char tileId) {
        System.out.println("handlePlaceTotem called: " + tileId);
        try { client.placeTotem(tileId); }
        catch (RemoteException e) { throw new RuntimeException(e); }
    }

    @Override
    public void handlePickCard(int cardId) {
        try { client.pickCard(cardId); }
        catch (RemoteException e) { throw new RuntimeException(e); }
    }

    @Override
    public void handleShowGames() {
        try {
            client.showGames();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleRefreshGames() {
        try { client.refreshGames(); }
        catch (RemoteException e) { throw new RuntimeException(e); }
    }

    @Override
    public void handleSkipTurn() {
        try { client.skipTurn(); }
        catch (RemoteException e) { throw new RuntimeException(e); }
    }

    @Override
    public void handleSkipExtraPick() {
        try { client.skipExtraPick(); }
        catch (RemoteException e) { throw new RuntimeException(e); }
    }

    @Override
    public void onError(GameException e) {
        System.out.println(e.getMessage());
        String msg = e.getMessage();
        boolean isJoinError = msg != null &&
                (msg.contains("Nickname") || msg.contains("Game is already full"));

        if (isJoinError && joinGameController != null) {
            joinGameController.showError(msg);
        } else if (boardController != null) {
            boardController.showToast(msg);
        }
    }

    @Override
    public void showDelta(GameCreatedEvent e) {
        lobbyNicknames.clear();
        lobbyTotems.clear();
        lobbyTotalPlayers = e.numPlayers();
        lobbyNicknames.add(e.nicknameFirst());
        lobbyTotems.add(e.totemFirst());

        //System.out.println("showDelta GameCreatedEvent: " + lobbyNicknames + " total=" + lobbyTotalPlayers);

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/lobby.fxml"));
                Parent root = loader.load();
                lobbyController = loader.getController();

                lobbyController.setStage(JavaFXApp.getStage());
                lobbyController.setHandler(this);
                lobbyController.setNickname(myNickname);

                JavaFXApp.getStage().getScene().setRoot(root);
                JavaFXApp.getStage().setMaximized(true);

                lobbyController.updatePlayers(lobbyNicknames, lobbyTotems, lobbyTotalPlayers);

            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    @Override
    public void showDelta(PlayerJoinedEvent e) {
        lobbyNicknames.add(e.nickname());
        lobbyTotems.add(e.totem());

        List<String> nicksCopy  = new ArrayList<>(lobbyNicknames);
        List<Totem>  totemsCopy = new ArrayList<>(lobbyTotems);
        int total = lobbyNicknames.size() + e.missingPlayers();

        Platform.runLater(() -> {
            try {
                if (lobbyController == null) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(
                            "/it/polimi/ingsw/is26am41/fxml/lobby.fxml"));
                    Parent root = loader.load();
                    lobbyController = loader.getController();
                    lobbyController.setStage(JavaFXApp.getStage());
                    lobbyController.setHandler(this);
                    lobbyController.setNickname(myNickname);

                    JavaFXApp.getStage().getScene().setRoot(root);
                    JavaFXApp.getStage().setMaximized(true);
                }

                lobbyController.updatePlayers(nicksCopy, totemsCopy, total);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @Override
    public void setJoiningGameTotalPlayers(int totalPlayers) {
        this.lobbyTotalPlayers = totalPlayers;
    }

    @Override
    public void showDelta(GameStartedEvent e) {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/board.fxml"));
                Parent root = loader.load();

                boardController = loader.getController();
                boardController.setHandler(this);
                boardController.setMyNickname(myNickname);
                boardController.setupOfferTrack(e.nicknames().size());

                JavaFXApp.getStage().getScene().setRoot(root);
                //JavaFXApp.getStage().setMaximized(true);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

    }

    @Override
    public void showDelta(TotemPlacedEvent e) {
        Platform.runLater(() -> {
            if (boardController != null)
                boardController.handleTotemPlaced(e);
        });
    }

    @Override
    public void showDelta(CardPickedEvent e) {
        Platform.runLater(() -> {
            if (boardController != null)
                boardController.handleCardPicked(e);
        });
    }

    @Override
    public void showDelta(FoodBonusPickedEvent e) {

    }

    @Override
    public void showDelta(TurnChangedEvent e) {
        System.out.println("TurnChangedEvent received: " + e.nextPlayerNickname()
                + " action: " + e.requiredAction());
        Platform.runLater(() -> {
            if (boardController != null)
                boardController.setCurrentPlayer(e.nextPlayerNickname(), e.requiredAction());
        });
    }

    @Override
    public void showDelta(GameEndedEvent e) {
        isGameEnded = true;
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/endGame.fxml"));
                Parent root = loader.load();

                JavaFXApp.getStage().setMaximized(true);

                EndGameController controller = loader.getController();
                controller.setStage(JavaFXApp.getStage());
                controller.setHandler(this);
                controller.setMyNickname(myNickname);
                controller.setResults(e);
                JavaFXApp.getStage().getScene().setRoot(root);

                System.out.println("GameEndedEvent received: " + e.scores());

            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    @Override
    public void showDelta(EndOfTurnEvent e) {
        Platform.runLater(() -> {
            if (boardController != null)
                boardController.handleEndOfTurn(e);
        });

    }

    @Override
    public void showDelta(RowsUpdatedEvent e) {
    }

    //events
    @Override
    public void showDelta(HuntResolvedEvent e) {
        if (boardController == null) return;
        boardController.addResolutionSection("Hunt ", ppFood(e.ppGains(), e.foodGains()));
    }

    @Override
    public void showDelta(SustenanceResolvedEvent e) {
        if (boardController == null) return;
        boardController.addResolutionSection("Sustenance", ppFood(e.ppLosses(), e.foodLosses()));
    }

    @Override
    public void showDelta(CavePaintingResolvedEvent e) {
        if (boardController == null) return;
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.ppChanges().forEach((p, v) -> put(m, p, "pp " + signed(v)));
        boardController.addResolutionSection("Cave Painting", m);
    }

    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {
        if (boardController == null) return;
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.winners().forEach((p, v) -> put(m, p, "pp " + signed(v)));
        e.losers() .forEach((p, v) -> put(m, p, "pp " + signed(v)));
        boardController.addResolutionSection("Shamanic Ritual", m);
    }

    @Override
    public void showBoard(ClientCardRow upperRow, ClientCardRow lowerRow,
                          List<ClientTurnOrderSlot> turnOrderTile, List<ClientOfferTile> offerTrack,
                          Era currentEra, int currentRound, String currentPlayer,
                          List<ClientPlayer> players, Era nextCardEra) {
        Platform.runLater(() -> {
            if (boardController == null) {
                System.out.println("boardController is null!");
                return;
            }
            System.out.println("showBoard called, updating board...");
            boardController.updateBoard(upperRow, lowerRow, turnOrderTile, offerTrack,
                    currentEra, currentRound, currentPlayer, players, nextCardEra);
        });
    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {
    }

    @Override
    public void onReady() {
        // javafx non ancora inizializzato, chiamo showGames() nel LoginController
    }

    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {
        System.out.println(">>> [ENTRY] showEntry chiamata"
                + " isQuitting=" + isQuitting + " isGameEnded=" + isGameEnded);
        if (isQuitting) {
            isQuitting = false;
            return;
        }

        if (isGameEnded) {
            isGameEnded = false;
            return;
        }

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/joinGame.fxml"));
                Parent root = loader.load();
                joinGameController = loader.getController();
                System.out.println(">>> showEntry su GUIView " + System.identityHashCode(this) + " joinController set=" + joinGameController);
                joinGameController.setStage(JavaFXApp.getStage());
                joinGameController.setHandler(this);
                joinGameController.setGames(games);
                JavaFXApp.getStage().getScene().setRoot(root);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @Override
    public void showDelta(PlayerQuitEvent e) {
        System.out.println(">>> [QUIT] PlayerQuitEvent nickname=" + e.nickname() + " io=" + myNickname);
        Platform.runLater(() -> {
            try {
                System.out.println(">>> carico quit.fxml");
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/quit.fxml"));
                Parent root = loader.load();
                System.out.println(">>> quit.fxml caricato, controller=" + loader.getController());

                QuitController controller = loader.getController();

                controller.setBackToHomeAction(() -> {
                    try {
                        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource(
                                "/it/polimi/ingsw/is26am41/fxml/login.fxml"));
                        Parent homeRoot = homeLoader.load();

                        LoginController loginController = homeLoader.getController();
                        loginController.setStage(JavaFXApp.getStage());
                        loginController.setHandler(this);

                        JavaFXApp.getStage().getScene().setRoot(homeRoot);
                        JavaFXApp.getStage().setMaximized(true);

                        boardController = null;
                        lobbyController = null;
                        joinGameController = null;
                        leaderboardRoot = null;
                        leaderboardPreviousRoot = null;
                        leaderboardController = null;
                        lobbyNicknames.clear();
                        lobbyTotems.clear();
                        lobbyTotalPlayers = 0;
                        isQuitting = false;
                        isGameEnded = false;

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });

                String message1 = e.nickname().equals(myNickname)
                        ? "Your journey has ended"
                        : "A tribe has fallen silent";
                String message2 = e.nickname().equals(myNickname)
                        ? "Your name will be remembered through the ages."
                        : e.nickname() + " has left the game.";
                controller.setMessage(message1, message2);

                JavaFXApp.getStage().getScene().setRoot(root);
                JavaFXApp.getStage().setMaximized(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @Override
    public void showDelta(LeaderboardEvent e) {
        Platform.runLater(() -> {
            try {
                Parent currentRoot = JavaFXApp.getStage().getScene().getRoot();

                // La leaderboard è già aperta: aggiorna solo dati e filtro.
                if (currentRoot == leaderboardRoot
                        && leaderboardController != null) {

                    leaderboardController.setLeaderboard(e);
                    return;
                }

                // Prima apertura: memorizza Home o EndGame.
                leaderboardPreviousRoot = currentRoot;

                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/leaderboard.fxml"
                ));

                leaderboardRoot = loader.load();
                leaderboardController = loader.getController();

                leaderboardController.setHandler(this);
                leaderboardController.setLeaderboard(e);

                leaderboardController.setBackAction(() -> {
                    JavaFXApp.getStage().getScene().setRoot(leaderboardPreviousRoot);

                    leaderboardRoot = null;
                    leaderboardPreviousRoot = null;
                    leaderboardController = null;
                });

                JavaFXApp.getStage().getScene().setRoot(leaderboardRoot);
                JavaFXApp.getStage().setMaximized(true);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @Override
    public void onConnectionLost() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/it/polimi/ingsw/is26am41/fxml/connectionLost.fxml"));

                Parent root = loader.load();

                JavaFXApp.getStage().getScene().setRoot(root);
                JavaFXApp.getStage().setMaximized(true);

                boardController = null;
                lobbyController = null;
                joinGameController = null;
                leaderboardRoot = null;
                leaderboardPreviousRoot = null;
                leaderboardController = null;

                lobbyNicknames.clear();
                lobbyTotems.clear();
                lobbyTotalPlayers = 0;

                isQuitting = false;
                isGameEnded = false;

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    // helpers
    private static String signed(int v) { return (v > 0 ? "+" : "") + v; }

    private void put(Map<String, List<String>> m, String player, String stat) {
        m.computeIfAbsent(player, k -> new ArrayList<>()).add(stat);
    }

    private Map<String, List<String>> ppFood(Map<String, Integer> pp, Map<String, Integer> food) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        pp.forEach((p, v)   -> put(m, p, "pp "   + signed(v)));
        food.forEach((p, v) -> put(m, p, "food " + signed(v)));
        return m;
    }
}
