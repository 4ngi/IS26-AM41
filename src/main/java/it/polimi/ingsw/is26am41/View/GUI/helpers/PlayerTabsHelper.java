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
    private HBox tribeSidePanel;
    private VBox myTribePanel;
    private StackPane overlayHost;
    private StackPane previewOverlay;

    public PlayerTabsHelper(HBox playerTabsContainer) {
        this.playerTabsContainer = playerTabsContainer;
    }

    public void setTribeSidePanel(HBox tribeSidePanel) {
        this.tribeSidePanel = tribeSidePanel;
    }
    public void setMyTribePanel(VBox p)       { this.myTribePanel = p; }
    public void setOverlayHost(StackPane host) { this.overlayHost = host; }

    // ─────────────────────────────────────────────────────────
    // Aggiorna il pannello laterale
    // ─────────────────────────────────────────────────────────
    public void update(List<ClientPlayer> players,
                       String currentPlayer,
                       String myNickname) {
        if (tribeSidePanel == null || myTribePanel == null) {
            return;
        }

        myTribePanel.getChildren().clear();
        tribeSidePanel.getChildren().clear();

        ClientPlayer me = players.stream()
                .filter(p -> p.getNickname().equals(myNickname))
                .findFirst()
                .orElse(null);

        if (me != null) {
            myTribePanel.getChildren().add(buildMyTribeSection(me, currentPlayer));
        }

        for (ClientPlayer player : players) {
            if (player.getNickname().equals(myNickname)) {
                continue;
            }

            tribeSidePanel.getChildren().add(
                    buildOpponentSection(player, currentPlayer)
            );
        }
    }

    // ─────────────────────────────────────────────────────────
    // Costruisce una sezione giocatore completa
    // ─────────────────────────────────────────────────────────
    private VBox buildMyTribeSection(ClientPlayer player, String currentPlayer) {
        ClientPlayer.ClientTribe tribe = player.getTribe();

        VBox section = new VBox(10);
        section.getStyleClass().add("my-tribe-section");
        section.setPadding(new Insets(18, 12, 20, 12));

        HBox title = buildTribeTitle(player, "my-tribe-title");

        Region titleSpacer = new Region();
        titleSpacer.setPrefHeight(14);
        titleSpacer.setMinHeight(14);
        titleSpacer.setMaxHeight(14);

        // Prima riga: PP, Food, numero totale personaggi
        HBox topStats = new HBox(8);
        topStats.setAlignment(javafx.geometry.Pos.CENTER);

        topStats.getChildren().addAll(
                buildStatBox("pp", player.getPP()),
                buildStatBox("food", player.getFood()),
                buildStatBox("characters", tribe.getTotCount())
        );

        // Personaggi: due righe da tre
        VBox characterGrid = new VBox(6);
        characterGrid.setAlignment(javafx.geometry.Pos.CENTER);

        HBox firstCharacterRow = new HBox(12);
        firstCharacterRow.setAlignment(javafx.geometry.Pos.CENTER);
        firstCharacterRow.getChildren().addAll(
                buildTribeMetric("hunter", tribe.getHunterCount()),
                buildTribeMetric("gatherer", tribe.getGathererCount()),
                buildTribeMetric("builder", tribe.getBuilderCount())
        );

        HBox secondCharacterRow = new HBox(12);
        secondCharacterRow.setAlignment(javafx.geometry.Pos.CENTER);
        secondCharacterRow.getChildren().addAll(
                buildTribeMetric("shaman", tribe.getShamanCount()),
                buildTribeMetric("artist", tribe.getArtistCount()),
                buildTribeMetric("inventor", tribe.getInventorCount())
        );

        characterGrid.getChildren().addAll(firstCharacterRow, secondCharacterRow);

        StackPane firstDivider = buildTribeDivider();

        // Ultima riga: valori speciali
        HBox bonuses = new HBox(8);
        bonuses.setAlignment(javafx.geometry.Pos.CENTER);

        bonuses.getChildren().addAll(
                buildTribeMetric("builder-discount", tribe.getBuildersDiscount()),
                buildTribeMetric("shaman-stars", tribe.getShamanStars()),
                buildTribeMetric("inventor-symbols", tribe.getDistinctInventorIconCount())
        );

        StackPane secondDivider = buildTribeDivider();

        VBox buildings = buildMyBuildingsSection(tribe);

        StackPane thirdDivider = buildTribeDivider();

        section.getChildren().addAll(
                title,
                titleSpacer,
                topStats,
                firstDivider,
                characterGrid,
                secondDivider,
                bonuses,
                thirdDivider,
                buildings
        );

        return section;
    }

    private VBox buildOpponentSection(ClientPlayer player, String currentPlayer) {
        ClientPlayer.ClientTribe tribe = player.getTribe();

        VBox card = new VBox(12);
        card.getStyleClass().add("opponent-tribe-card");
        card.setPadding(new Insets(10));
        card.setPrefHeight(250);
        card.setMinHeight(250);
        card.setMaxHeight(250);
        card.setPrefWidth(270);
        card.setMinWidth(270);
        card.setMaxWidth(270);
        if (player.getNickname().equals(currentPlayer)) {
            card.getStyleClass().add("opponent-tribe-current");
        }

        HBox title = buildTribeTitle(player, "opponent-tribe-title");

        // Prima riga: PP, Food, totale personaggi
        HBox topStats = new HBox(8);
        topStats.setAlignment(javafx.geometry.Pos.CENTER);

        topStats.getChildren().addAll(
                buildStatBox("pp", player.getPP()),
                buildStatBox("food", player.getFood()),
                buildStatBox("characters", tribe.getTotCount())
        );

        // Personaggi: tutti su un'unica riga
        HBox characters = new HBox(6);
        characters.setAlignment(javafx.geometry.Pos.CENTER);

        characters.getChildren().addAll(
                buildCompactTribeMetric("hunter", tribe.getHunterCount()),
                buildCompactTribeMetric("gatherer", tribe.getGathererCount()),
                buildCompactTribeMetric("builder", tribe.getBuilderCount()),
                buildCompactTribeMetric("shaman", tribe.getShamanCount()),
                buildCompactTribeMetric("artist", tribe.getArtistCount()),
                buildCompactTribeMetric("inventor", tribe.getInventorCount())
        );

        // Riga bonus
        HBox bonuses = new HBox(8);
        bonuses.setAlignment(javafx.geometry.Pos.CENTER);

        bonuses.getChildren().addAll(
                buildTribeMetric("builder-discount", tribe.getBuildersDiscount()),
                buildTribeMetric("shaman-stars", tribe.getShamanStars()),
                buildTribeMetric("inventor-symbols", tribe.getDistinctInventorIconCount())
        );

        VBox buildings = buildOpponentBuildingsSection(tribe);

        card.getChildren().addAll(
                title,
                topStats,
                characters,
                bonuses,
                buildings
        );

        return card;
    }
    private HBox buildTribeTitle(ClientPlayer player, String titleStyleClass) {
        Region totemDot = new Region();
        totemDot.getStyleClass().add("totem-color-dot");
        totemDot.setPrefSize(12, 12);
        totemDot.setMinSize(12, 12);
        totemDot.setMaxSize(12, 12);
        totemDot.setStyle(
                "-fx-background-color: " + totemColor(player.getTotem()) + ";" +
                "-fx-background-radius: 100;" +
                "-fx-border-radius: 100;" +
                "-fx-border-color: rgba(255, 240, 200, 0.45);" +
                "-fx-border-width: 1;"
        );

        Label nickname = new Label(player.getNickname());
        nickname.getStyleClass().add(titleStyleClass);

        HBox title = new HBox(14, nickname, totemDot);
        title.setAlignment(javafx.geometry.Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        return title;
    }

    private VBox buildStatBox(String type, int value) {
        VBox box = new VBox(2);
        box.getStyleClass().addAll("tribe-stat-box", "tribe-stat-" + type);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setPrefWidth(62);
        box.setMinWidth(62);

        Region icon = new Region();
        icon.getStyleClass().addAll("tribe-stat-icon", "tribe-stat-icon-" + type);
        icon.setPrefSize(24, 24);
        icon.setMinSize(24, 24);
        icon.setMaxSize(24, 24);

        Label number = new Label(String.valueOf(value));
        number.getStyleClass().add("tribe-stat-value");

        box.getChildren().addAll(icon, number);
        return box;
    }

    private VBox buildTribeMetric(String type, int value) {
        VBox metric = new VBox(3);
        metric.getStyleClass().addAll("tribe-metric", "tribe-metric-" + type);
        metric.setAlignment(javafx.geometry.Pos.CENTER);
        metric.setPrefWidth(58);
        metric.setMinWidth(58);

        Region icon = new Region();
        icon.getStyleClass().addAll("tribe-metric-icon", "tribe-icon-" + type);
        icon.setPrefSize(28, 28);
        icon.setMinSize(28, 28);
        icon.setMaxSize(28, 28);

        Label count = new Label(String.valueOf(value));
        count.getStyleClass().add("tribe-metric-count");

        metric.getChildren().addAll(icon, count);

        return metric;
    }

    private VBox buildMyBuildingsSection(ClientPlayer.ClientTribe tribe) {
        VBox section = new VBox(5);
        section.getStyleClass().add("tribe-buildings-section");

        FlowPane buildings = new FlowPane(4, 4);
        buildings.setAlignment(javafx.geometry.Pos.CENTER);
        buildings.setPrefWrapLength(240);

        for (ClientBuilding building : tribe.getBuildings()) {
            buildings.getChildren().add(buildingCardSlot(building, false));
        }

        if (tribe.getBuildings().isEmpty()) {
            Label empty = new Label("No buildings");
            empty.getStyleClass().add("tribe-no-buildings");
            buildings.getChildren().add(empty);
        }

        section.getChildren().addAll(buildings);

        return section;
    }

    private VBox buildOpponentBuildingsSection(ClientPlayer.ClientTribe tribe) {
        VBox section = new VBox(5);
        section.getStyleClass().add("opponent-buildings-section");

        HBox buildings = new HBox(4);
        buildings.setAlignment(javafx.geometry.Pos.CENTER);

        List<ClientBuilding> ownedBuildings = tribe.getBuildings();
        int visibleBuildings = Math.min(5, ownedBuildings.size());

        for (int i = 0; i < visibleBuildings; i++) {
            buildings.getChildren().add(buildingCardSlot(ownedBuildings.get(i), true));
        }

        if (ownedBuildings.size() > 5) {
            Label hiddenCount = new Label("+" + (ownedBuildings.size() - 5));
            hiddenCount.getStyleClass().add("opponent-hidden-buildings");
            buildings.getChildren().add(hiddenCount);
        }

        if (ownedBuildings.isEmpty()) {
            Label empty = new Label("No buildings");
            empty.getStyleClass().add("tribe-no-buildings");
            buildings.getChildren().add(empty);
        }

        section.getChildren().addAll(buildings);

        return section;
    }

    private VBox buildCompactTribeMetric(String type, int value) {
        VBox metric = new VBox(2);
        metric.getStyleClass().addAll(
                "tribe-metric",
                "tribe-metric-compact",
                "tribe-metric-" + type
        );
        metric.setAlignment(javafx.geometry.Pos.CENTER);
        metric.setPrefWidth(36);
        metric.setMinWidth(36);

        Region icon = new Region();
        icon.getStyleClass().addAll(
                "tribe-metric-icon",
                "tribe-metric-icon-compact",
                "tribe-icon-" + type
        );
        icon.setPrefSize(24, 24);
        icon.setMinSize(24, 24);
        icon.setMaxSize(24, 24);

        Label count = new Label(String.valueOf(value));
        count.getStyleClass().add("tribe-metric-count");

        metric.getChildren().addAll(icon, count);

        return metric;
    }

    // ─────────────────────────────────────────────────────────
    // Slot con immagine carta building
    // ─────────────────────────────────────────────────────────

    private StackPane buildTribeDivider() {
        Region line = new Region();
        line.getStyleClass().add("tribe-design-divider");
        line.setPrefWidth(185);
        line.setMinWidth(185);
        line.setMaxWidth(185);
        line.setPrefHeight(1);
        line.setMinHeight(1);
        line.setMaxHeight(1);

        StackPane wrapper = new StackPane(line);
        wrapper.setPadding(new Insets(3, 0, 3, 0));

        return wrapper;
    }

    private StackPane buildingCardSlot(ClientBuilding building, boolean compact) {
        double width = compact ? 18 : 26;
        double height = compact ? 27 : 38;

        StackPane slot = new StackPane();
        slot.setPrefSize(width, height);
        slot.setMinSize(width, height);
        slot.setMaxSize(width, height);
        slot.setPickOnBounds(true);

        slot.getStyleClass().add(compact
                ? "opponent-building-slot"
                : "tribe-building-slot");

        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Front/card_"
                + String.format("%03d", building.getCardId()) + ".png";

        var stream = getClass().getResourceAsStream(path);

        if (stream != null) {
            Image cardImage = new Image(stream);

            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(width - 2);
            imageView.setFitHeight(height - 2);
            imageView.setPreserveRatio(true);

            slot.getChildren().add(imageView);

            slot.setOnMouseEntered(e -> showPreview(cardImage));
            slot.setOnMouseExited(e -> hidePreview());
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
            case RED    -> "#D64545";
            case BLUE   -> "#4D7EE8";
            case YELLOW -> "#E7BE3A";
            case WHITE  -> "#F2F2F2";
            case PURPLE -> "#9A5BE0";
            default     -> "#B45A5A";
        };
    }
}