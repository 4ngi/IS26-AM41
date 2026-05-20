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
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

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

    // ── FXML — Binding ──────────────────────────────────────
    @FXML private ImageView boardBgImage;
    @FXML private StackPane boardRoot;

    // ── FXML — Zona Alta ────────────────────────────────────
    @FXML private HBox zoneUpperLeft;
    @FXML private HBox zoneUpperCenter;
    @FXML private HBox zoneUpperRight;

    // ── FXML — Zona Media ───────────────────────────────────
    @FXML private HBox zoneFixed;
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
    @FXML private StackPane recapPanel;
    @FXML private ImageView recapFrontImage;
    @FXML private ImageView recapBackImage;

    // ── Helpers ─────────────────────────────────────────────
    private OfferTrackHelper offerTrackHelper;
    private TurnOrderHelper turnOrderHelper;
    private CardRowHelper cardRowHelper;
    private PlayerTabsHelper playerTabsHelper;

    // ─────────────────────────────────────────────────────────
    // Setters
    // ─────────────────────────────────────────────────────────
    public void setHandler(GUIActionsHandler h) {
        this.handler = h;
        if (offerTrackHelper != null) offerTrackHelper.setHandler(h);
        if (cardRowHelper != null)    cardRowHelper.setHandler(h);
    }

    public void setMyNickname(String nickname) {
        this.myNickname = nickname;
        if (offerTrackHelper != null) offerTrackHelper.setMyNickname(nickname);
        if (cardRowHelper != null)    cardRowHelper.setMyNickname(nickname);
    }

    public void setCurrentPlayer(String currentPlayer, String requiredAction) {
        this.currentPlayer = currentPlayer;
        offerTrackHelper.setCurrentPlayer(currentPlayer);
        cardRowHelper.setCurrentPlayer(currentPlayer);
        cardRowHelper.setRequiredAction(requiredAction);
        if (!lastOfferTrack.isEmpty()) {
            offerTrackHelper.update(lastOfferTrack);
            cardRowHelper.refresh();
        }

        Platform.runLater(() -> updateTurnLabel(currentPlayer, requiredAction));
    }

    // ─────────────────────────────────────────────────────────
    // initialize() — chiamato da JavaFX dopo il caricamento FXML
    // ─────────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        boardBgImage.fitWidthProperty().bind(boardRoot.widthProperty());
        boardBgImage.fitHeightProperty().bind(boardRoot.heightProperty());
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/BoardBackground.png");
        if (bg != null) boardBgImage.setImage(new Image(bg));

        var front = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/Cards/riepilogo.png");
        if (front != null) recapFrontImage.setImage(new Image(front));

        var back = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/Cards/riepilogo_back1.png");
        if (back != null) recapBackImage.setImage(new Image(back));

        // Inizializza helpers
        offerTrackHelper = new OfferTrackHelper(
                offerSlotA, offerSlotB, offerSlotC, offerSlotD,
                offerSlotE, offerSlotF, offerSlotG);
        turnOrderHelper  = new TurnOrderHelper(zoneFixed);
        cardRowHelper    = new CardRowHelper(
                zoneUpperLeft, zoneUpperCenter, zoneUpperRight,
                zoneLowerLeft, zoneLowerCenter, zoneLowerRight);
        playerTabsHelper = new PlayerTabsHelper(playerTabsContainer);

        // Propaga state già impostato prima di initialize
        if (handler != null)    offerTrackHelper.setHandler(handler);
        if (myNickname != null) offerTrackHelper.setMyNickname(myNickname);
        if (myNickname != null) cardRowHelper.setMyNickname(myNickname);
        if (handler != null)    cardRowHelper.setHandler(handler);
    }

    // ─────────────────────────────────────────────────────────
    // setupOfferTrack — va chiamato una sola volta
    // ─────────────────────────────────────────────────────────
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
    public void updateBoard(ClientCardRow upperRow,
                            ClientCardRow lowerRow,
                            List<ClientTurnOrderSlot> turnOrderTile,
                            List<ClientOfferTile> offerTrack,
                            Era currentEra,
                            int currentRound,
                            String currentPlayer,
                            List<ClientPlayer> players) {
        Platform.runLater(() -> {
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
            playerTabsHelper.update(players, currentPlayer);
            updateTurnLabel(currentPlayer,
                    cardRowHelper.getRequiredAction());
        });
    }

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
    public void handleTotemPlaced(TotemPlacedEvent e) {
        offerTrackHelper.setLastPlayers(lastPlayers);
        offerTrackHelper.handleTotemPlaced(e, turnOrderHelper.getTurnOrderSlots());
    }

    // ─────────────────────────────────────────────────────────
    // handleCardPicked
    // ─────────────────────────────────────────────────────────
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
        playerTabsHelper.update(lastPlayers, currentPlayer);
    }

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

        // 2. Aggiorna food/pp del giocatore in lastPlayers
        lastPlayers.stream()
                .filter(p -> p.getNickname().equals(e.slot().playerNickname()))
                .findFirst()
                .ifPresent(p -> {
                    p.setFood(e.slot().foodAfter());
                    p.setPP(e.slot().ppAfter());
                });

        // 3. Metti il totem sullo slot corretto della turn order tile
        lastPlayers.stream()
                .filter(p -> p.getNickname().equals(e.slot().playerNickname()))
                .findFirst()
                .ifPresent(player -> {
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
        playerTabsHelper.update(lastPlayers, currentPlayer);
    }

    // ─────────────────────────────────────────────────────────
    // Info rows refreshed message
    // ─────────────────────────────────────────────────────────
    public void showRowsRefreshedNotification() {
        Label label = new Label("Rows refreshed ...");
        label.getStyleClass().add("rows-refreshed-label");
        label.setMouseTransparent(true);
        StackPane.setAlignment(label, javafx.geometry.Pos.CENTER);
        StackPane.setMargin(label, new javafx.geometry.Insets(0, 0, 150, 0)); // sposta in alto

        boardRoot.getChildren().add(label);

        // Appare lentamente
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(800), label);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Poi scompare lentamente
        javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(1200), label);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(javafx.util.Duration.seconds(1));
        fadeOut.setOnFinished(e -> boardRoot.getChildren().remove(label));

        // Prima appare, poi scompare
        javafx.animation.SequentialTransition seq = new javafx.animation.SequentialTransition(
                fadeIn, fadeOut);
        seq.play();
    }

    // ─────────────────────────────────────────────────────────
    // Info button
    // ─────────────────────────────────────────────────────────
    @FXML
    private void onInfoClicked() {
        boolean opening = !recapPanel.isVisible();
        recapPanel.setVisible(opening);
        recapPanel.setManaged(opening);
    }

    // ─────────────────────────────────────────────────────────
    // Utility
    // ─────────────────────────────────────────────────────────
    private void setSlotVisible(StackPane slot, boolean visible) {
        slot.setVisible(visible);
        slot.setManaged(visible);
    }
}