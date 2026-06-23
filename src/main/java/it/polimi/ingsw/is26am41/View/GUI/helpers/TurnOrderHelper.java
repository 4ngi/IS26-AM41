package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientTurnOrderSlot;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

public class TurnOrderHelper {

    private final HBox zoneFixed;
    private final List<StackPane> turnOrderSlots = new ArrayList<>();

    /**
     * Creates the helper responsible for rendering the turn-order tile.
     *
     * @param zoneFixed container that holds the turn-order tile
     */
    public TurnOrderHelper(HBox zoneFixed) {
        this.zoneFixed = zoneFixed;
    }

    /**
     * Returns the visual slots used to display the players' totems.
     *
     * @return list of turn-order slots
     */
    public List<StackPane> getTurnOrderSlots() { return turnOrderSlots; }

    // ─────────────────────────────────────────────────────────
    // Setup iniziale — va chiamato una sola volta
    // ─────────────────────────────────────────────────────────
    /**
     * Initializes the turn-order tile and creates one totem slot for each player.
     *
     * @param numPlayers number of players in the game
     */
    public void setup(int numPlayers) {
        double cardW = 80, cardH = 140, totemW = 44, totemH = 38;

        // Vertical centers of the totem slots, calibrated in pixels on a 140px-high tile.
        double[][] yCenters = {
                {}, {},
                {29, 55},
                {25, 51, 77},
                {13, 39, 65, 91},
                {6, 32, 58, 84, 110}
        };

        String totPath = "/it/polimi/ingsw/is26am41/Images/TurnOrderTiles/turn_order_"
                + numPlayers + "p.png";
        ImageView bgImage = new ImageView();
        bgImage.setFitWidth(cardW);
        bgImage.setFitHeight(cardH);
        bgImage.setPreserveRatio(false);
        var stream = getClass().getResourceAsStream(totPath);
        if (stream != null) bgImage.setImage(new Image(stream));

        Pane overlay = new Pane();
        overlay.setPrefSize(cardW, cardH);
        turnOrderSlots.clear();

        double[] yPos = yCenters[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            StackPane slot = new StackPane();
            slot.setLayoutX((cardW - totemW) / 2.0);
            slot.setLayoutY(yPos[i] - totemH / 2.0);
            slot.setPrefSize(totemW, totemH);
            turnOrderSlots.add(slot);
            overlay.getChildren().add(slot);
        }

        StackPane container = new StackPane(bgImage, overlay);
        container.setPrefSize(cardW, cardH);
        zoneFixed.getChildren().setAll(container);
    }

    // ─────────────────────────────────────────────────────────
    // Aggiorna i totem sugli slot
    // ─────────────────────────────────────────────────────────
    /**
     * Updates the displayed totems according to the current turn-order state.
     *
     * @param turnOrderTile current client-side turn-order slots
     */
    public void update(List<ClientTurnOrderSlot> turnOrderTile) {
        List<ClientTurnOrderSlot> sorted = turnOrderTile.stream()
                .sorted(java.util.Comparator.comparingInt(ClientTurnOrderSlot::getPosition))
                .toList();

        for (int i = 0; i < turnOrderSlots.size(); i++) {
            StackPane slot = turnOrderSlots.get(i);
            slot.getChildren().clear();
            if (i < sorted.size() && sorted.get(i).isBusy()) {
                String totemName = sorted.get(i).getPlayer().getTotem().name().toLowerCase();
                String path = "/it/polimi/ingsw/is26am41/Images/Totems/Angled/totem_"
                        + totemName + "_angled.png";
                var s = getClass().getResourceAsStream(path);
                if (s != null) {
                    ImageView iv = new ImageView(new Image(s));
                    iv.setFitWidth(slot.getPrefWidth());
                    iv.setFitHeight(slot.getPrefHeight());
                    iv.setPreserveRatio(true);
                    slot.getChildren().add(iv);
                }
            }
        }
    }
}