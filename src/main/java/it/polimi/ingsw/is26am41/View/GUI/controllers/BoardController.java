package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EndOfTurnEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TotemPlacedEvent;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import it.polimi.ingsw.is26am41.View.GUI.helpers.CardRowHelper;
import it.polimi.ingsw.is26am41.View.GUI.helpers.OfferTrackHelper;
import it.polimi.ingsw.is26am41.View.GUI.helpers.PlayerTabsHelper;
import it.polimi.ingsw.is26am41.View.GUI.helpers.TurnOrderHelper;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BoardController {

    // ── State ────────────────────────────────────────────────
    private GUIActionsHandler handler;
    private String myNickname;
    private String currentPlayer;
    private List<ClientPlayer> lastPlayers      = new ArrayList<>();
    private List<ClientOfferTile> lastOfferTrack = new ArrayList<>();
    private ClientCardRow lastUpperRow;
    private ClientCardRow lastLowerRow;
    @FXML private Label turnLabel;
    @FXML private Label roundInfoLabel;
    @FXML private Label eraInfoLabel;

    // ── FXML — Binding ──────────────────────────────────────
    @FXML private ImageView boardBgImage;
    @FXML private StackPane boardRoot;

    // ── FXML — Zona Alta ────────────────────────────────────
    @FXML private HBox zoneUpperLeft;
    @FXML private HBox zoneUpperCenter;
    @FXML private HBox zoneUpperRight;

    // ── FXML — Zona Media ───────────────────────────────────
    @FXML private HBox zoneFixed;
    @FXML private ImageView nextDeckBackImage;
    @FXML private StackPane nextDeckBackSlot;
    @FXML private HBox zoneOfferTrack;
    @FXML private StackPane offerSlotA;
    @FXML private StackPane offerSlotB;
    @FXML private StackPane offerSlotC;
    @FXML private StackPane offerSlotD;
    @FXML private StackPane offerSlotE;
    @FXML private StackPane offerSlotF;
    @FXML private StackPane offerSlotG;

    // ── FXML — Zona Bassa ───────────────────────────────────
    @FXML private HBox zoneLowerLeft;
    @FXML private HBox zoneLowerCenter;
    @FXML private HBox zoneLowerRight;

    // ── FXML — Tab giocatori ────────────────────────────────
    @FXML private HBox playerTabsContainer;

    // ── FXML — Recap card ───────────────────────────────────
    @FXML private Button infoButton;
    @FXML private Button buildingsInfoButton;
    private StackPane buildingsOverlay;
    @FXML private StackPane recapPanel;
    @FXML private ImageView recapFrontImage;
    @FXML private ImageView recapBackImage;

    // FXML tribes
    @FXML private HBox tribeSidePanel;
    @FXML private VBox myTribePanel;

    // ── events management  ───────────────────────────────────
    private StackPane resolutionOverlay;
    private VBox resolutionContent;   // contiene una sezione per evento
    private Timeline hideTimer;

    // ── building error label  ───────────────────────────────────
    private Label toastLabel;

    // ──  skip / quit  ───────────────────────────────────
    @FXML private Button skipButton;

    // ── Helpers ─────────────────────────────────────────────
    private OfferTrackHelper offerTrackHelper;
    private TurnOrderHelper turnOrderHelper;
    private CardRowHelper cardRowHelper;
    private PlayerTabsHelper playerTabsHelper;

    // ─────────────────────────────────────────────────────────
    // Setters
    // ─────────────────────────────────────────────────────────
    /**
     * Sets the action handler used to forward user interactions.
     *
     * @param h GUI action handler
     */
    public void setHandler(GUIActionsHandler h) {
        this.handler = h;
        if (offerTrackHelper != null) offerTrackHelper.setHandler(h);
        if (cardRowHelper != null)    cardRowHelper.setHandler(h);
    }

    /**
     * Sets the nickname associated with the local player.
     *
     * @param nickname local player nickname
     */
    public void setMyNickname(String nickname) {
        this.myNickname = nickname;
        if (offerTrackHelper != null) offerTrackHelper.setMyNickname(nickname);
        if (cardRowHelper != null)    cardRowHelper.setMyNickname(nickname);
    }

    /**
     * Updates the current player and the action required for the current turn.
     *
     * @param currentPlayer nickname of the current player
     * @param requiredAction action required from the current player
     */
    public void setCurrentPlayer(String currentPlayer, String requiredAction) {
        this.currentPlayer = currentPlayer;
        offerTrackHelper.setCurrentPlayer(currentPlayer);
        offerTrackHelper.setRequiredAction(requiredAction);
        cardRowHelper.setCurrentPlayer(currentPlayer);
        cardRowHelper.setRequiredAction(requiredAction);
        if (!lastOfferTrack.isEmpty()) {
            offerTrackHelper.update(lastOfferTrack);
            cardRowHelper.refresh();
        }

        Platform.runLater(() -> {
            updateTurnLabel(currentPlayer, requiredAction);
            updateSkipButton();

            if (!lastPlayers.isEmpty()) {
                playerTabsHelper.update(lastPlayers, this.currentPlayer, myNickname);
            }
        });


    }

    // ─────────────────────────────────────────────────────────
    // initialize() — chiamato da JavaFX dopo il caricamento FXML
    // ─────────────────────────────────────────────────────────
    /**
     * Initializes JavaFX bindings, board images, and view helpers after FXML loading.
     */
    @FXML
    public void initialize() {
        boardBgImage.fitWidthProperty().bind(boardRoot.widthProperty());
        boardBgImage.fitHeightProperty().bind(boardRoot.heightProperty());

        boardRoot.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) return;

            String css = getClass()
                    .getResource("/it/polimi/ingsw/is26am41/css/boxStyle.css")
                    .toExternalForm();

            if (!newScene.getStylesheets().contains(css)) {
                newScene.getStylesheets().add(css);
            }
        });

        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/BoardBackground.png");
        if (bg != null) boardBgImage.setImage(new Image(bg));

        var front = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/Cards/riepilogo.png");
        if (front != null) recapFrontImage.setImage(new Image(front));

        var back = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/Cards/riepilogo_back1.png");
        if (back != null) recapBackImage.setImage(new Image(back));

        // Inizializza helpers
        offerTrackHelper = new OfferTrackHelper(
                offerSlotA, offerSlotB, offerSlotC, offerSlotD,
                offerSlotE, offerSlotF, offerSlotG,
                boardRoot.widthProperty());
        turnOrderHelper  = new TurnOrderHelper(zoneFixed);
        cardRowHelper    = new CardRowHelper(
                zoneUpperLeft, zoneUpperCenter, zoneUpperRight,
                zoneLowerLeft, zoneLowerCenter, zoneLowerRight,
                boardRoot.widthProperty(),
                boardRoot);
        playerTabsHelper = new PlayerTabsHelper(playerTabsContainer);
        playerTabsHelper.setTribeSidePanel(tribeSidePanel);
        playerTabsHelper.setMyTribePanel(myTribePanel);
        playerTabsHelper.setOverlayHost(boardRoot);

        // Propaga state già impostato prima di initialize
        if (handler != null)    offerTrackHelper.setHandler(handler);
        if (myNickname != null) offerTrackHelper.setMyNickname(myNickname);
        if (myNickname != null) cardRowHelper.setMyNickname(myNickname);
        if (handler != null)    cardRowHelper.setHandler(handler);

        // ── Scaling automatico ───────────────────────────────────
        boardRoot.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) return;
            newScene.windowProperty().addListener((obsW, oldWin, newWin) -> {
                if (newWin == null) return;
                attachScaling(newWin);
            });
        });
    }


    private void attachScaling(javafx.stage.Window window) {
        final double BASE_WIDTH  = 1440.0;
        final double BASE_HEIGHT = 900.0;

        javafx.beans.value.ChangeListener<Number> scaleListener = (obs, oldVal, newVal) -> {
            double scaleX = window.getWidth()  / BASE_WIDTH;
            double scaleY = window.getHeight() / BASE_HEIGHT;
            double scale  = Math.min(scaleX, scaleY);
            boardRoot.setScaleX(scale);
            boardRoot.setScaleY(scale);
        };

        window.widthProperty().addListener(scaleListener);
        window.heightProperty().addListener(scaleListener);

        Platform.runLater(() -> {
            double scaleX = window.getWidth()  / BASE_WIDTH;
            double scaleY = window.getHeight() / BASE_HEIGHT;
            double scale  = Math.min(scaleX, scaleY);
            boardRoot.setScaleX(scale);
            boardRoot.setScaleY(scale);
        });
    }

    // ─────────────────────────────────────────────────────────
    // setupOfferTrack — va chiamato una sola volta
    // ─────────────────────────────────────────────────────────
    /**
     * Configures visible offer track slots and turn order for the selected player count.
     *
     * @param numPlayers number of players in the game
     */
    public void setupOfferTrack(int numPlayers) {
        int slots = numPlayers + 2;
        setSlotVisible(offerSlotE, slots >= 5);
        setSlotVisible(offerSlotF, slots >= 6);
        setSlotVisible(offerSlotG, slots >= 7);
        turnOrderHelper.setup(numPlayers);
    }

    // ─────────────────────────────────────────────────────────
    // updateBoard
    // ─────────────────────────────────────────────────────────
    /**
     * Updates all board areas with the latest client-side game state.
     *
     * @param upperRow current upper card row
     * @param lowerRow current lower card row
     * @param turnOrderTile current turn order slots
     * @param offerTrack current offer track tiles
     * @param currentEra current game era
     * @param currentRound current round number
     * @param currentPlayer nickname of the current player
     * @param players current players
     * @param nextCardEra era of the next card deck
     */
    public void updateBoard(ClientCardRow upperRow,
                            ClientCardRow lowerRow,
                            List<ClientTurnOrderSlot> turnOrderTile,
                            List<ClientOfferTile> offerTrack,
                            Era currentEra,
                            int currentRound,
                            String currentPlayer,
                            List<ClientPlayer> players, Era nextCardEra) {
        Platform.runLater(() -> {
            System.out.println(">>> [updateBoard] ricevuti: " +
                    players.stream().map(p -> p.getNickname()+" pp="+p.getPP()+" food="+p.getFood()).toList());
            this.lastPlayers    = players;
            this.lastOfferTrack = offerTrack;
            this.lastUpperRow   = upperRow;
            this.lastLowerRow   = lowerRow;
            offerTrackHelper.setLastPlayers(players);
            cardRowHelper.setLastOfferTrack(offerTrack);
            cardRowHelper.setCurrentPlayer(currentPlayer);

            cardRowHelper.updateUpperRow(upperRow);
            cardRowHelper.updateLowerRow(lowerRow);
            offerTrackHelper.update(offerTrack);
            turnOrderHelper.update(turnOrderTile);
            updateNextDeckBack(nextCardEra);
            updateGameInfo(currentRound, currentEra);
            playerTabsHelper.update(players, currentPlayer, myNickname);
            updateTurnLabel(currentPlayer,
                    cardRowHelper.getRequiredAction());
            updateSkipButton();
        });
    }

    /**
     * Updates the next deck card-back image according to the supplied era.
     *
     * @param nextCardEra era of the next available deck
     */
    private void updateNextDeckBack(Era nextCardEra) {
        if (nextDeckBackImage == null) return;

        if (nextCardEra == null || "INVALID".equals(nextCardEra.name())) {
            nextDeckBackImage.setImage(null);
            nextDeckBackImage.setVisible(false);
            nextDeckBackSlot.setVisible(false);
            nextDeckBackSlot.setManaged(false);
            return;
        }

        String normalizedEra = nextCardEra.name()
                .replace("ERA_", "")
                .replace("ERA", "")
                .trim();

        String fileName = switch (normalizedEra) {
            case "I", "1" -> "tribe_era_1.png";
            case "II", "2" -> "tribe_era_2.png";
            case "III", "3" -> "tribe_era_3.png";
            default -> null;
        };

        if (fileName == null) {
            nextDeckBackImage.setImage(null);
            nextDeckBackImage.setVisible(false);
            nextDeckBackSlot.setVisible(false);
            nextDeckBackSlot.setManaged(false);
            return;
        }

        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Back/" + fileName;
        var stream = getClass().getResourceAsStream(path);

        if (stream == null) {
            nextDeckBackImage.setImage(null);
            nextDeckBackImage.setVisible(false);
            nextDeckBackSlot.setVisible(false);
            nextDeckBackSlot.setManaged(false);
            return;
        }

        nextDeckBackImage.setImage(new Image(stream));
        nextDeckBackImage.setVisible(true);
        nextDeckBackSlot.setVisible(true);
        nextDeckBackSlot.setManaged(true);
    }

    /**
     * Updates the round and era labels displayed on the board.
     *
     * @param currentRound current round number
     * @param currentEra current game era
     */
    private void updateGameInfo(int currentRound, Era currentEra) {
        if (roundInfoLabel != null) {
            roundInfoLabel.setText(String.valueOf(currentRound));
        }

        if (eraInfoLabel != null && currentEra != null) {
            String eraText = currentEra.name()
                    .replace("ERA_", "")
                    .replace("ERA", "")
                    .trim();
            eraInfoLabel.setText(eraText);
        }
    }

    /**
     * Updates the turn label according to the active player and required action.
     *
     * @param currentPlayer nickname of the current player
     * @param requiredAction action required during the turn
     */
    private void updateTurnLabel(String currentPlayer, String requiredAction) {
        if (myNickname != null && myNickname.equals(currentPlayer)) {
            String action = switch (requiredAction) {
                case "PLACE_TOTEM" -> "place totem";
                case "PICK_CARD"   -> "pick card";
                default            -> requiredAction.toLowerCase().replace("_", " ");
            };
            turnLabel.setText("It's your turn: " + action);
            turnLabel.getStyleClass().removeAll("turn-label-waiting");
            if (!turnLabel.getStyleClass().contains("turn-label-active"))
                turnLabel.getStyleClass().add("turn-label-active");
        } else {
            turnLabel.setText("Waiting for " + currentPlayer + "...");
            turnLabel.getStyleClass().removeAll("turn-label-active");
            if (!turnLabel.getStyleClass().contains("turn-label-waiting"))
                turnLabel.getStyleClass().add("turn-label-waiting");
        }
    }

    // ─────────────────────────────────────────────────────────
    // handleTotemPlaced
    // ─────────────────────────────────────────────────────────
    /**
     * Updates the offer track after a totem placement event.
     *
     * @param e totem placement event
     */
    public void handleTotemPlaced(TotemPlacedEvent e) {
        offerTrackHelper.setLastPlayers(lastPlayers);
        offerTrackHelper.handleTotemPlaced(e, turnOrderHelper.getTurnOrderSlots());
    }

    // ─────────────────────────────────────────────────────────
    // handleCardPicked
    // ─────────────────────────────────────────────────────────
    /**
     * Updates visible cards, remaining picks, and player tabs after a card selection.
     *
     * @param e card selection event
     */
    public void handleCardPicked(CardPickedEvent e) {
        // Rimuovi la carta dalla row locale
        if (e.fromUpperRow()) lastUpperRow.removeCardById(e.cardsAcquired().cardId());
        else                  lastLowerRow.removeCardById(e.cardsAcquired().cardId());

        // Aggiorna remaining picks
        lastOfferTrack.stream()
                .filter(t -> t.isBusy() && t.getPlayer().getNickname().equals(e.playerNickname()))
                .findFirst()
                .ifPresent(t -> {
                    t.setRemainingPicks(true, e.upRemainingPicks());
                    t.setRemainingPicks(false, e.downRemainingPicks());
                });

        cardRowHelper.setLastOfferTrack(lastOfferTrack);
        cardRowHelper.refresh();
        playerTabsHelper.update(lastPlayers, currentPlayer, myNickname);
        updateSkipButton();
    }

    /**
     * Updates board elements after the end of a player's turn.
     *
     * @param e end-of-turn event
     */
    public void handleEndOfTurn(EndOfTurnEvent e) {
        // 1. Rimuovi il totem dalla offer tile liberata
        char tileId = e.tile().tileId();
        List<StackPane> offerSlots = List.of(
                offerSlotA, offerSlotB, offerSlotC, offerSlotD,
                offerSlotE, offerSlotF, offerSlotG);
        int idx = tileId - 'A';
        if (idx >= 0 && idx < offerSlots.size()) {
            StackPane slot = offerSlots.get(idx);
            slot.getChildren().removeIf(n -> n instanceof ImageView
                    && "totem".equals(n.getUserData()));
        }

        // 2. Metti il totem sullo slot corretto della turn order tile
        lastPlayers.stream()
                .filter(p -> p.getNickname().equals(e.slot().playerNickname()))
                .findFirst()
                .ifPresent(player -> {
                    System.out.println(">>> handleEndOfTurn SETTA " + player.getNickname()
                            + " food=" + e.slot().foodAfter() + " pp=" + e.slot().ppAfter()
                            + " (prima era pp=" + player.getPP() + ")");
                    int slotPos = e.slot().slotPosition() - 1; // 1-based → 0-based
                    if (slotPos >= 0 && slotPos < turnOrderHelper.getTurnOrderSlots().size()) {
                        StackPane turnSlot = turnOrderHelper.getTurnOrderSlots().get(slotPos);
                        turnSlot.getChildren().clear();
                        String totemName = player.getTotem().name().toLowerCase();
                        String path = "/it/polimi/ingsw/is26am41/Images/Totems/Angled/totem_"
                                + totemName + "_angled.png";
                        var s = getClass().getResourceAsStream(path);
                        if (s != null) {
                            ImageView iv = new ImageView(new Image(s));
                            iv.setFitWidth(turnSlot.getPrefWidth());
                            iv.setFitHeight(turnSlot.getPrefHeight());
                            iv.setPreserveRatio(true);
                            turnSlot.getChildren().add(iv);
                        }
                    }
                });

        // 4. Aggiorna i tab giocatori con food/pp aggiornati
        //playerTabsHelper.update(lastPlayers, currentPlayer, myNickname);
    }

    // ─────────────────────────────────────────────────────────
    // handle events
    // ─────────────────────────────────────────────────────────
    /**
     * Adds a resolution summary section to the board overlay.
     *
     * @param header title of the resolution section
     * @param perPlayer resolution details grouped by player nickname
     */
    public void addResolutionSection(String header, Map<String, List<String>> perPlayer) {
        Platform.runLater(() -> {
            for (ClientPlayer p : lastPlayers) {
                System.out.println(">>> [RESOLUTION] " + p.getNickname()
                        + " food=" + p.getFood() + " pp=" + p.getPP());
            }
            ensureResolutionOverlay();

            Label h = new Label(header);
            h.getStyleClass().add("resolution-event-header");

            FlowPane players = new FlowPane(28, 10);
            players.setPadding(new Insets(2, 0, 0, 14));
            perPlayer.forEach((nick, stats) -> {
                Label name = new Label(nick + ":");
                name.getStyleClass().add("resolution-player-name");

                VBox statCol = new VBox(2);
                for (String s : stats) {
                    Label l = new Label(s);
                    l.getStyleClass().add("resolution-stat");
                    if (s.contains("-"))      l.getStyleClass().add("resolution-stat-loss");
                    else if (s.contains("+")) l.getStyleClass().add("resolution-stat-gain");
                    statCol.getChildren().add(l);
                }

                HBox playerEntry = new HBox(8, name, statCol);   // nome : [pp / food]
                playerEntry.setAlignment(Pos.TOP_LEFT);
                players.getChildren().add(playerEntry);
            });

            VBox section = new VBox(4, h, players);
            section.getStyleClass().add("resolution-section");
            resolutionContent.getChildren().add(section);

            restartHideTimer();
        });
    }

    /**
     * Creates the event resolution overlay when it is not already available.
     */
    private void ensureResolutionOverlay() {
        if (resolutionOverlay != null) return;

        resolutionContent = new VBox(18);
        resolutionContent.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Resolving events...");
        title.getStyleClass().add("resolution-title");

        VBox panel = new VBox(16, title, resolutionContent);
        panel.getStyleClass().add("resolution-panel");
        panel.setAlignment(Pos.TOP_LEFT);
        panel.setMaxWidth(Region.USE_PREF_SIZE);
        panel.setMaxHeight(Region.USE_PREF_SIZE);

        resolutionOverlay = new StackPane(panel);
        resolutionOverlay.getStyleClass().add("resolution-overlay");
        resolutionOverlay.setAlignment(Pos.CENTER);
        boardRoot.getChildren().add(resolutionOverlay);
    }

    /**
     * Restarts the timer that automatically hides the resolution overlay.
     */
    private void restartHideTimer() {
        if (hideTimer != null) hideTimer.stop();
        hideTimer = new Timeline(new KeyFrame(Duration.seconds(4), e -> hideResolutionOverlay()));
        hideTimer.play();
    }

    /**
     * Removes the event resolution overlay from the board.
     */
    public void hideResolutionOverlay() {
        if (hideTimer != null) hideTimer.stop();
        if (resolutionOverlay != null) {
            boardRoot.getChildren().remove(resolutionOverlay);
            resolutionOverlay = null;
            resolutionContent = null;
        }
    }

    // ─────────────────────────────────────────────────────────
    // Info button
    // ─────────────────────────────────────────────────────────
    /**
     * Toggles the visibility of the recap panel.
     */
    @FXML
    private void onInfoClicked() {
        boolean opening = !recapPanel.isVisible();
        recapPanel.setVisible(opening);
        recapPanel.setManaged(opening);
    }

    // ─────────────────────────────────────────────────────────
    // Building error
    // ─────────────────────────────────────────────────────────
    /**
     * Displays a temporary toast message on the board.
     *
     * @param message text to display
     */
    public void showToast(String message) {
        Platform.runLater(() -> {
            if (toastLabel == null) {
                toastLabel = new Label();
                toastLabel.getStyleClass().add("board-toast");
                toastLabel.setMouseTransparent(true);
                StackPane.setAlignment(toastLabel, Pos.TOP_CENTER);
                StackPane.setMargin(toastLabel, new Insets(90, 0, 0, 0));
            }
            toastLabel.setText(message);
            if (!boardRoot.getChildren().contains(toastLabel))
                boardRoot.getChildren().add(toastLabel);
            toastLabel.setOpacity(0);

            FadeTransition in = new FadeTransition(Duration.millis(180), toastLabel);
            in.setToValue(1);
            PauseTransition stay = new PauseTransition(Duration.seconds(2.2));
            FadeTransition out = new FadeTransition(Duration.millis(400), toastLabel);
            out.setToValue(0);

            SequentialTransition seq = new SequentialTransition(in, stay, out);
            seq.setOnFinished(e -> boardRoot.getChildren().remove(toastLabel));
            seq.play();
        });
    }

    /**
     * Requests skipping the current turn action when allowed.
     */
    @FXML
    private void onSkipClicked() {
        if (handler == null) return;
        if ("pick extra card".equals(cardRowHelper.getRequiredAction())) {
            handler.handleSkipExtraPick();
        } else {
            handler.handleSkipTurn();
        }
    }

    /**
     * Enables or disables the skip button according to the current action state.
     */
    private void updateSkipButton() {
        String action = cardRowHelper.getRequiredAction();
        boolean iAmCurrent = myNickname != null && myNickname.equals(currentPlayer);

        boolean clickable;
        if (iAmCurrent && "pick extra card".equals(action)) {
            clickable = true;
        } else if (iAmCurrent && "pick card".equals(action)) {
            clickable = canSkipNormalPick();
        } else {
            clickable = false;
        }

        skipButton.setDisable(!clickable);
    }
    /**
     * Determines whether the local player can skip a normal card selection.
     *
     * @return {@code true} if the normal pick can be skipped
     */
    private boolean canSkipNormalPick() {
        // trova la mia offer tile
        ClientOfferTile myTile = lastOfferTrack.stream()
                .filter(t -> t.isBusy() && t.getPlayer() != null
                        && myNickname.equals(t.getPlayer().getNickname()))
                .findFirst().orElse(null);
        if (myTile == null) return false;

        boolean canPickUpper = myTile.getRemainingPicks(true)  > 0;
        boolean canPickLower = myTile.getRemainingPicks(false) > 0;

        // se in una riga da cui devo pescare ci sono characters → NON posso skippare
        if (canPickUpper && lastUpperRow != null && !lastUpperRow.getCharacters().isEmpty())
            return false;
        if (canPickLower && lastLowerRow != null && !lastLowerRow.getCharacters().isEmpty())
            return false;

        // posso skippare solo se ho ancora almeno una pick teorica (altrimenti il turno finirebbe da solo)
        return canPickUpper || canPickLower;
    }

    private StackPane quitConfirmOverlay;

    /**
     * Opens the confirmation dialog for leaving the current game.
     */
    @FXML
    private void onQuitClicked() {
        if (quitConfirmOverlay != null) return;

        Label header = new Label("Leave the game?");
        header.getStyleClass().add("mesos-dialog-header");

        Label content = new Label("This will end the game for all players. Are you sure?");
        content.getStyleClass().add("mesos-dialog-content");

        Button ok = new Button("OK");
        ok.getStyleClass().add("mesos-dialog-button");
        ok.setOnAction(e -> {
            closeQuitConfirm();
            if (handler != null) handler.handleQuit();
        });

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("mesos-dialog-button");
        cancel.setOnAction(e -> closeQuitConfirm());

        HBox buttons = new HBox(cancel, ok);
        buttons.getStyleClass().add("mesos-dialog-buttons");

        VBox panel = new VBox(header, content, buttons);
        panel.getStyleClass().add("mesos-dialog-panel");
        panel.setMaxWidth(Region.USE_PREF_SIZE);
        panel.setMaxHeight(Region.USE_PREF_SIZE);

        quitConfirmOverlay = new StackPane(panel);
        quitConfirmOverlay.getStyleClass().add("mesos-dialog-overlay");
        boardRoot.getChildren().add(quitConfirmOverlay);
    }

    /**
     * Closes the leave-game confirmation dialog.
     */
    private void closeQuitConfirm() {
        if (quitConfirmOverlay != null) {
            boardRoot.getChildren().remove(quitConfirmOverlay);
            quitConfirmOverlay = null;
        }
    }

    /**
     * Opens the building rules overlay.
     */
    @FXML
    private void onBuildingsInfo() {
        if (buildingsOverlay != null) return;

        ImageView img = new ImageView();
        var stream = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/Images/Rules/Rules-9.png");
        System.out.println(">>> buildings img stream = " + stream);   // null = path sbagliato
        if (stream != null) img.setImage(new Image(stream));
        img.setPreserveRatio(true);
        img.setFitWidth(900);   // dimensione immagine; regola a piacere

        buildingsOverlay = new StackPane(img);
        buildingsOverlay.getStyleClass().add("buildings-overlay");
        buildingsOverlay.setOnMouseClicked(e -> closeBuildingsOverlay());

        boardRoot.getChildren().add(buildingsOverlay);
    }

    /**
     * Closes the building rules overlay.
     */
    private void closeBuildingsOverlay() {
        if (buildingsOverlay != null) {
            boardRoot.getChildren().remove(buildingsOverlay);
            buildingsOverlay = null;
        }
    }
    // ─────────────────────────────────────────────────────────
    // Utility
    // ─────────────────────────────────────────────────────────
    /**
     * Updates the visibility and layout management state of an offer track slot.
     *
     * @param slot slot to update
     * @param visible whether the slot must be visible and managed
     */
    private void setSlotVisible(StackPane slot, boolean visible) {
        slot.setVisible(visible);
        slot.setManaged(visible);
    }
}