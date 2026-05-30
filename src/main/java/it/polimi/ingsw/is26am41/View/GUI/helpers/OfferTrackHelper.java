package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Model.Game.Events.TotemPlacedEvent;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientOfferTile;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Set;

public class OfferTrackHelper {

    private final StackPane offerSlotA, offerSlotB, offerSlotC, offerSlotD,
            offerSlotE, offerSlotF, offerSlotG;
    private final ReadOnlyDoubleProperty boardWidth;
    private final List<StackPane> allSlots;
    private final char[] allLetters = {'A', 'B', 'C', 'D', 'E', 'F', 'G'};

    private GUIActionsHandler handler;
    private List<ClientPlayer> lastPlayers;
    private String myNickname;
    private String currentPlayer;
    private String requiredAction = "";

    public OfferTrackHelper(StackPane a, StackPane b, StackPane c, StackPane d,
                            StackPane e, StackPane f, StackPane g,
                            ReadOnlyDoubleProperty boardWidth) {
        this.offerSlotA = a; this.offerSlotB = b; this.offerSlotC = c;
        this.offerSlotD = d; this.offerSlotE = e; this.offerSlotF = f;
        this.offerSlotG = g;
        this.allSlots = List.of(a, b, c, d, e, f, g);
        this.boardWidth = boardWidth;
    }

    public void setHandler(GUIActionsHandler h)        { this.handler = h; }
    public void setMyNickname(String n)                { this.myNickname = n; }
    public void setCurrentPlayer(String cp)            { this.currentPlayer = cp; }
    public void setLastPlayers(List<ClientPlayer> lp)  { this.lastPlayers = lp; }
    public void setRequiredAction(String ra) { this.requiredAction = ra; }

    // ─────────────────────────────────────────────────────────
    // Aggiorna la offer track
    // ─────────────────────────────────────────────────────────
    public void update(List<ClientOfferTile> offerTrack) {
        // Svuota tutti gli slot
        for (StackPane slot : allSlots) {
            slot.getChildren().clear();
            slot.setOnMouseClicked(null);
            slot.setOnMouseEntered(null);
            slot.setOnMouseExited(null);
            slot.setScaleX(1.0);
            slot.setScaleY(1.0);
            slot.setStyle("");
        }

        // Popola solo gli slot attivi
        for (ClientOfferTile tile : offerTrack) {
            char tileLetter = tile.getId();
            int idx = tileLetter - 'A';
            if (idx < 0 || idx >= allSlots.size()) continue;

            StackPane slot = allSlots.get(idx);
            slot.getChildren().add(buildOfferTileView(tile));

            if (tile.isBusy()) {
                addTotemToSlot(slot, tile.getPlayer().getTotem().name().toLowerCase());
            } else if (isMyTurn() && "place totem".equals(requiredAction) && handler != null) {
                addClickHandler(slot, tileLetter);
            }
        }

        // Nascondi slot inattivi
        Set<Character> activeLetters = offerTrack.stream()
                .map(ClientOfferTile::getId)
                .collect(java.util.stream.Collectors.toSet());
        for (int i = 0; i < allSlots.size(); i++) {
            boolean active = activeLetters.contains(allLetters[i]);
            allSlots.get(i).setVisible(active);
            allSlots.get(i).setManaged(active);
        }
    }

    // ─────────────────────────────────────────────────────────
    // Gestisce TotemPlacedEvent
    // ─────────────────────────────────────────────────────────
    public void handleTotemPlaced(TotemPlacedEvent e, List<StackPane> turnOrderSlots) {
        // 1. Svuota slot turn order liberato
        int clearedPos = e.clearedSlot().slotPosition() - 1;
        if (clearedPos >= 0 && clearedPos < turnOrderSlots.size())
            turnOrderSlots.get(clearedPos).getChildren().clear();

        // 2. Trova il totem del giocatore e aggiungilo alla offer tile
        if (lastPlayers == null) return;
        lastPlayers.stream()
                .filter(p -> p.getNickname().equals(e.playerNickname()))
                .findFirst()
                .ifPresent(player -> {
                    char tileLetter = e.occupiedTile().tileLetter();
                    int idx = tileLetter - 'A';
                    if (idx >= 0 && idx < allSlots.size())
                        addTotemToSlot(allSlots.get(idx),
                                player.getTotem().name().toLowerCase());
                });
    }

    // ─────────────────────────────────────────────────────────
    // Helpers privati
    // ─────────────────────────────────────────────────────────
    private boolean isMyTurn() {
        return myNickname != null && myNickname.equals(currentPlayer);
    }

    private void addTotemToSlot(StackPane slot, String totemName) {
        String path = "/it/polimi/ingsw/is26am41/Images/Totems/Angled/totem_"
                + totemName + "_angled.png";
        var s = getClass().getResourceAsStream(path);
        if (s == null) return;
        ImageView iv = new ImageView(new Image(s));
        iv.fitWidthProperty().bind(boardWidth.multiply(0.016));
        iv.setPreserveRatio(true);
        iv.setUserData("totem");
        StackPane.setAlignment(iv, Pos.TOP_CENTER);
        StackPane.setMargin(iv, new Insets(8, 0, 0, 0));
        slot.getChildren().add(iv);
    }

    private void addClickHandler(StackPane slot, char tileLetter) {
        javafx.animation.ScaleTransition scaleIn = new javafx.animation.ScaleTransition(
                javafx.util.Duration.millis(120), slot);
        scaleIn.setToX(1.08); scaleIn.setToY(1.08);

        javafx.animation.ScaleTransition scaleOut = new javafx.animation.ScaleTransition(
                javafx.util.Duration.millis(120), slot);
        scaleOut.setToX(1.0); scaleOut.setToY(1.0);

        slot.setOnMouseEntered(e -> scaleIn.playFromStart());
        slot.setOnMouseExited(e -> scaleOut.playFromStart());
        slot.setOnMouseClicked(e -> {
            e.consume();
            slot.setOnMouseClicked(null);
            slot.setOnMouseEntered(null);
            slot.setOnMouseExited(null);
            scaleOut.playFromStart();
            handler.handlePlaceTotem(tileLetter);
        });
        slot.setStyle("-fx-cursor: hand;");
    }

    private ImageView buildOfferTileView(ClientOfferTile tile) {
        ImageView iv = new ImageView();
        iv.fitWidthProperty().bind(boardWidth.multiply(0.055));
        iv.setPreserveRatio(true);
        String path = "/it/polimi/ingsw/is26am41/Images/OfferTiles/Front/offer_"
                + tile.getId() + ".png";
        var stream = getClass().getResourceAsStream(path);
        if (stream != null) iv.setImage(new Image(stream));
        return iv;
    }
}