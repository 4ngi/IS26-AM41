package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientBuilding;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class PlayerTabsHelper {

    private final HBox playerTabsContainer; // mantenuto per compatibilità FXML
    private VBox tribeSidePanel;
    private VBox myTribePanel;
    private Label otherTribesHeader;
    private StackPane overlayHost;
    private StackPane previewOverlay;

    public PlayerTabsHelper(HBox playerTabsContainer) {
        this.playerTabsContainer = playerTabsContainer;
    }

    public void setTribeSidePanel(VBox tribeSidePanel) {
        this.tribeSidePanel = tribeSidePanel;
    }
    public void setMyTribePanel(VBox p)       { this.myTribePanel = p; }
    public void setOtherTribesHeader(Label l) { this.otherTribesHeader = l; }
    public void setOverlayHost(StackPane host) { this.overlayHost = host; }

    // ─────────────────────────────────────────────────────────
    // Aggiorna il pannello laterale
    // ─────────────────────────────────────────────────────────
    public void update(List<ClientPlayer> players,
                       String currentPlayer,
                       String myNickname) {
        if (tribeSidePanel == null || myTribePanel == null) return;

        myTribePanel.getChildren().clear();
        tribeSidePanel.getChildren().clear();

        // My tribe (fissa in alto)
        ClientPlayer me = players.stream()
                .filter(p -> p.getNickname().equals(myNickname))
                .findFirst().orElse(null);
        if (me != null) {
            myTribePanel.getChildren().add(buildPlayerSection(me, true, currentPlayer));
        }

        // Header "Other players tribes" (già nell'FXML: solo show/hide)
        boolean hasOthers = players.stream()
                .anyMatch(p -> !p.getNickname().equals(myNickname));
        if (otherTribesHeader != null) {
            otherTribesHeader.setVisible(hasOthers);
            otherTribesHeader.setManaged(hasOthers);
        }

        // Altre tribù (scrollabili)
        for (ClientPlayer p : players) {
            if (p.getNickname().equals(myNickname)) continue;
            tribeSidePanel.getChildren().add(buildPlayerSection(p, false, currentPlayer));
        }
    }

    // ─────────────────────────────────────────────────────────
    // Costruisce una sezione giocatore completa
    // ─────────────────────────────────────────────────────────
    private VBox buildPlayerSection(ClientPlayer p,
                                    boolean isMe,
                                    String currentPlayer) {
        String bgColor = totemColor(p.getTotem());
        ClientPlayer.ClientTribe t = p.getTribe();

        VBox section = new VBox(5);
        section.getStyleClass().add("tribe-section");
        section.setStyle("-fx-background-color: " + bgColor +
                "; -fx-padding: 10 12 10 12;");

        // ── Nome ────────────────────────────────────────────
        Label name = new Label(isMe ? "My tribe" : p.getNickname());
        name.getStyleClass().add(isMe ? "tribe-my-title" : "tribe-player-title");
        section.getChildren().add(name);

        // ── Separatore ──────────────────────────────────────
        section.getChildren().add(makeSep());

        // ── Stats principali ────────────────────────────────
        section.getChildren().addAll(
                statLabel("Food",         String.valueOf(p.getFood())),
                statLabel("PP",           String.valueOf(p.getPP()))
        );

        // ── Separatore ──────────────────────────────────────
        section.getChildren().add(makeSep());

        // ── Stats tribù ─────────────────────────────────────
        section.getChildren().addAll(
                statLabel("Hunters",      String.valueOf(t.getHunterCount())),
                statLabel("Gatherers",    String.valueOf(t.getGathererCount())),
                statLabel("Artists",      String.valueOf(t.getArtistCount())),
                statLabel("Shamans",      t.getShamanCount() + "  stars: " + t.getShamanStars()),
                statLabel("Inventors",    t.getInventorCount() + "  distinct: " + t.getDistinctInventorIconCount()),
                statLabel("Builders",     t.getBuilderCount() + "  discount: " + t.getBuildersDiscount()),
                statLabel("Buildings PP", String.valueOf(t.getBuildingsPP()))
        );

        // ── Separatore ──────────────────────────────────────
        section.getChildren().add(makeSep());

        // ── Slot building ────────────────────────────────────
        Label buildLabel = new Label("buildings");
        buildLabel.getStyleClass().add("tribe-section-label");
        section.getChildren().add(buildLabel);

        FlowPane buildingSlots = new FlowPane(4, 4);
        buildingSlots.setPrefWrapLength(190);

        // Carte building già pescate (con immagine + tooltip)
        for (ClientBuilding b : t.getBuildings()) {
            buildingSlots.getChildren().add(buildingCardSlot(b));
        }
        // Slot vuoti fino a 6
        for (int i = t.getBuildings().size(); i < 6; i++) {
            buildingSlots.getChildren().add(emptyBuildingSlot());
        }
        section.getChildren().add(buildingSlots);

        // ── Separatore finale ────────────────────────────────
        section.getChildren().add(makeSep());

        return section;
    }

    // ─────────────────────────────────────────────────────────
    // Slot con immagine carta building
    // ─────────────────────────────────────────────────────────
    private StackPane buildingCardSlot(ClientBuilding b) {
        StackPane slot = new StackPane();
        slot.setPrefSize(28, 40);
        slot.setPickOnBounds(true);
        slot.setStyle("-fx-background-color: rgba(255,255,255,0.25);" +
                "-fx-border-color: rgba(255,255,255,0.5);" +
                "-fx-border-radius: 4; -fx-background-radius: 4;");
        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Front/card_"
                + String.format("%03d", b.getCardId()) + ".png";
        var stream = getClass().getResourceAsStream(path);
        System.out.println(">>> card stream per " + b.getCardId() + " = " + stream);
        if (stream != null) {
            Image cardImage = new Image(stream);
            ImageView iv = new ImageView(cardImage);
            iv.setFitWidth(26);
            iv.setFitHeight(38);
            iv.setPreserveRatio(true);
            slot.getChildren().add(iv);

            slot.setOnMouseEntered(e -> {
                System.out.println(">>> hover ENTER building " + b.getCardId());
                showPreview(cardImage);
            });
            slot.setOnMouseExited(e -> hidePreview());
            System.out.println(">>> handler INSTALLATI per building " + b.getCardId());
        }
        return slot;
    }

    private void showPreview(Image cardImage) {
        System.out.println(">>> showPreview chiamato, overlayHost=" + overlayHost + " previewOverlay=" + previewOverlay);
        if (overlayHost == null || previewOverlay != null) return;

        ImageView big = new ImageView(cardImage);
        big.setPreserveRatio(true);
        big.setFitWidth(200);   // dimensione anteprima; regola a piacere

        StackPane panel = new StackPane(big);
        panel.getStyleClass().add("building-preview-panel");
        panel.setMaxWidth(Region.USE_PREF_SIZE);
        panel.setMaxHeight(Region.USE_PREF_SIZE);

        previewOverlay = new StackPane(panel);
        previewOverlay.getStyleClass().add("building-preview-overlay");
        previewOverlay.setMouseTransparent(true);   // evita flicker
        // ancora l'anteprima sul lato destro (sopra le tribù)
        StackPane.setAlignment(previewOverlay, javafx.geometry.Pos.CENTER_RIGHT);
        previewOverlay.setTranslateX(-20);          // un po' staccata dal bordo destro

        overlayHost.getChildren().add(previewOverlay);
    }

    private void hidePreview() {
        if (overlayHost != null && previewOverlay != null) {
            overlayHost.getChildren().remove(previewOverlay);
            System.out.println(">>> anteprima aggiunta a overlayHost");
            previewOverlay = null;
        }
    }

    // ─────────────────────────────────────────────────────────
    // Slot vuoto tratteggiato
    // ─────────────────────────────────────────────────────────
    private StackPane emptyBuildingSlot() {
        StackPane slot = new StackPane();
        slot.setPrefSize(28, 40);
        slot.setStyle("-fx-border-color: rgba(255,255,255,0.25);" +
                "-fx-border-style: dashed;" +
                "-fx-border-radius: 4; -fx-background-radius: 4;");
        return slot;
    }

    // ─────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────
    private Region makeSep() {
        Region sep = new Region();
        sep.getStyleClass().add("tribe-popup-separator");
        sep.setMaxWidth(Double.MAX_VALUE);
        sep.setPrefHeight(1);
        return sep;
    }

    private Label statLabel(String key, String value) {
        Label l = new Label(key + ":   " + value);
        l.getStyleClass().add("tribe-stat-label");
        return l;
    }

    private String totemColor(Totem totem) {
        return switch (totem) {
            case RED    -> "rgb(200, 60, 60)";
            case BLUE   -> "rgb(50, 90, 200)";
            case YELLOW -> "rgb(200, 170, 40)";
            case WHITE  -> "rgb(210, 210, 210)";
            case PURPLE -> "rgb(140, 50, 190)";
            default     -> "rgb(180, 80, 80)";
        };
    }
}