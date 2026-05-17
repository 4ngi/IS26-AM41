package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;

import java.util.List;

public class BoardController {

    // ── Binding ─────────────────────────────────────────────
    @FXML private ImageView boardBgImage;
    @FXML private StackPane boardRoot;

    // ── Zona Alta ─────────────────────────────────────────────
    @FXML private HBox zoneUpperLeft;
    @FXML private HBox zoneUpperCenter;
    @FXML private HBox zoneUpperRight;

    // ── Zona Media ────────────────────────────────────────────
    @FXML private HBox zoneFixed;

    @FXML private HBox zoneOfferTrack;
    @FXML private StackPane offerSlotA;
    @FXML private StackPane offerSlotB;
    @FXML private StackPane offerSlotC;
    @FXML private StackPane offerSlotD;
    @FXML private StackPane offerSlotE;
    @FXML private StackPane offerSlotF;
    @FXML private StackPane offerSlotG;

    // ── Zona Bassa ────────────────────────────────────────────
    @FXML private HBox zoneLowerLeft;
    @FXML private HBox zoneLowerCenter;
    @FXML private HBox zoneLowerRight;

    // ── Tab giocatori ─────────────────────────────────────────
    @FXML private HBox playerTabsContainer;

    // ── Recap card ─────────────────────────────────────────
    @FXML private Button infoButton;
    @FXML private StackPane recapPanel;
    @FXML private ImageView recapCardImage;

    // ─────────────────────────────────────────────────────────
    // Chiamato da JavaFX dopo il caricamento dell'FXML
    // ─────────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        boardBgImage.fitWidthProperty().bind(boardRoot.widthProperty());
        boardBgImage.fitHeightProperty().bind(boardRoot.heightProperty());

        // Carica immagine BoardBackground
        var bg = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/BoardBackground.png");
        if (bg != null) boardBgImage.setImage(new Image(bg));

        // Carica carta recap — sostituisci con il nome corretto
        var recap = getClass().getResourceAsStream(
                "/it/polimi/ingsw/is26am41/images/Cards/riepilogo.png");
        if (recap != null) recapCardImage.setImage(new Image(recap));
    }

    // ─────────────────────────────────────────────────────────
    // Configura l'offer track in base al numero di giocatori.
    // Va chiamato UNA SOLA VOLTA all'inizio della partita.
    // numPlayers: 2→4 slot, 3→5, 4→6, 5→7
    // ─────────────────────────────────────────────────────────
    public void setupOfferTrack(int numPlayers) {
        // Offer track slots
        int slots = numPlayers + 2;
        setSlotVisible(offerSlotE, slots >= 5);
        setSlotVisible(offerSlotF, slots >= 6);
        setSlotVisible(offerSlotG, slots >= 7);

        // Turn order tile — unica carta nella zona fissa
        String totPath = "/it/polimi/ingsw/is26am41/Images/TurnOrderTiles/turn_order_"
                + numPlayers + "p.png";
        ImageView iv = new ImageView();
        iv.setFitWidth(70);
        iv.setFitHeight(100);
        iv.setPreserveRatio(true);
        var stream = getClass().getResourceAsStream(totPath);
        System.out.println("TurnOrder stream: " + stream + " path: " + totPath);
        if (stream != null) iv.setImage(new Image(stream));
        System.out.println("zoneFixed children before: " + zoneFixed.getChildren().size());
        System.out.println("stream: " + stream);
        System.out.println("iv image: " + iv.getImage());
        zoneFixed.getChildren().setAll(iv);
        System.out.println("zoneFixed children after: " + zoneFixed.getChildren().size());
    }

    private void setSlotVisible(StackPane slot, boolean visible) {
        slot.setVisible(visible);
        slot.setManaged(visible);
    }

    // ─────────────────────────────────────────────────────────
    // Aggiorna tutta la board.
    // Chiamato da GUIView.showBoard() — sempre sul thread JavaFX.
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
            System.out.println("updateBoard called, upperRow characters: "
                    + upperRow.getCharacters().size());
            updateUpperRow(upperRow);
            updateLowerRow(lowerRow);
            updateOfferTrack(offerTrack);
            updatePlayerTabs(players, currentPlayer);
        });
    }

    // ─────────────────────────────────────────────────────────
    // Zona alta: upper card row
    // ─────────────────────────────────────────────────────────
    private void updateUpperRow(ClientCardRow row) {
        // Centro: personaggi
        zoneUpperCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : row.getCharacters())
            zoneUpperCenter.getChildren().add(buildCardView(c.getId()));

        // Sinistra: eventi
        zoneUpperLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : row.getEvents())
            zoneUpperLeft.getChildren().add(buildCardView(e.getId()));
        for (ClientCardRow.ClientEventRow s : row.getSustenances())
            zoneUpperLeft.getChildren().add(buildCardView(s.getId()));
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneUpperLeft.setVisible(hasEvents);
        zoneUpperLeft.setManaged(hasEvents);

        // Destra: buildings
        zoneUpperRight.getChildren().clear();
        for (ClientBuilding b : row.getBuildings())
            zoneUpperRight.getChildren().add(buildCardView(b.getId()));
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneUpperRight.setVisible(hasBuildings);
        zoneUpperRight.setManaged(hasBuildings);
    }

    // ─────────────────────────────────────────────────────────
    // Zona bassa: lower card row
    // ─────────────────────────────────────────────────────────
    private void updateLowerRow(ClientCardRow row) {
        // Centro: personaggi
        zoneLowerCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : row.getCharacters())
            zoneLowerCenter.getChildren().add(buildCardView(c.getId()));

        // Sinistra: eventi
        zoneLowerLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : row.getEvents())
            zoneLowerLeft.getChildren().add(buildCardView(e.getId()));
        for (ClientCardRow.ClientEventRow s : row.getSustenances())
            zoneLowerLeft.getChildren().add(buildCardView(s.getId()));
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneLowerLeft.setVisible(hasEvents);
        zoneLowerLeft.setManaged(hasEvents);

        // Destra: buildings
        zoneLowerRight.getChildren().clear();
        for (ClientBuilding b : row.getBuildings())
            zoneLowerRight.getChildren().add(buildCardView(b.getId()));
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneLowerRight.setVisible(hasBuildings);
        zoneLowerRight.setManaged(hasBuildings);
    }

    // ─────────────────────────────────────────────────────────
    // Offer track (zona 2)
    // ─────────────────────────────────────────────────────────
    private void updateOfferTrack(List<ClientOfferTile> offerTrack) {
        List<StackPane> slots = List.of(
                offerSlotA, offerSlotB, offerSlotC, offerSlotD,
                offerSlotE, offerSlotF, offerSlotG
        );
        for (int i = 0; i < slots.size(); i++) {
            StackPane slot = slots.get(i);
            slot.getChildren().clear();
            if (i < offerTrack.size()) {
                ClientOfferTile tile = offerTrack.get(i);
                ImageView img = buildOfferTileView(tile);
                slot.getChildren().add(img);

                if (tile.isBusy()) {
                    Label occupiedLabel = new Label(tile.getPlayer().getNickname());
                    occupiedLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");
                    slot.getChildren().add(occupiedLabel);
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // Tab giocatori in fondo
    // ─────────────────────────────────────────────────────────
    private void updatePlayerTabs(List<ClientPlayer> players, String currentPlayer) {
        playerTabsContainer.getChildren().clear();

        for (ClientPlayer p : players) {
            String bgColor = "-fx-background-color: " + totemColor(p.getTotem()) + ";";

            // ── Intestazione ──────────────────────────────────────
            Label name = new Label(p.getNickname());
            name.getStyleClass().add("player-tab-label");
            Label stats = new Label("PP: " + p.getPP() + "  Food: " + p.getFood());
            stats.getStyleClass().add("tribe-stat-label");
            VBox header = new VBox(2, name, stats);

            // ── Pannello tribù ────────────────────────────────────
            VBox panel = new VBox(6);
            panel.getStyleClass().add("tribe-panel-inner");
            panel.setStyle(bgColor);
            panel.setVisible(false);
            panel.setManaged(false);
            fillTribePanel(panel, p);

            // ── Tab completo ──────────────────────────────────────
            VBox tab = new VBox(0, panel, header);
            tab.getStyleClass().add("player-tab");
            if (p.getNickname().equals(currentPlayer))
                tab.getStyleClass().add("player-tab-active");
            tab.setStyle(bgColor);

            tab.setOnMouseClicked(e -> {
                boolean opening = !panel.isVisible();
                panel.setVisible(opening);
                panel.setManaged(opening);
                header.setVisible(!opening);
                header.setManaged(!opening);
            });

            VBox wrapper = new VBox();
            wrapper.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
            wrapper.getChildren().add(tab);
            playerTabsContainer.getChildren().add(wrapper);
        }
    }

    private String totemColor(Totem totem) {
        return switch (totem) {
            case RED    -> "rgba(200, 60, 60, 0.75)";
            case BLUE   -> "rgba(50, 90, 200, 0.75)";
            case YELLOW -> "rgba(200, 170, 40, 0.75)";
            case WHITE  -> "rgba(210, 210, 210, 0.75)";
            case PURPLE -> "rgba(140, 50, 190, 0.75)";
            default     -> "rgba(180, 80, 80, 0.75)";
        };
    }

    private void fillTribePanel(VBox panel, ClientPlayer p) {
        ClientPlayer.ClientTribe t = p.getTribe();

        Label title = new Label(p.getNickname() );
        title.getStyleClass().add("tribe-popup-title");

        Region sep = new Region();
        sep.getStyleClass().add("tribe-popup-separator");
        sep.setMaxWidth(Double.MAX_VALUE);

        panel.getChildren().addAll(
                title, sep,
                statLabel("Food",          String.valueOf(p.getFood())),
                statLabel("PP",            String.valueOf(p.getPP())),
                statLabel("Hunters",       String.valueOf(t.getHunterCount())),
                statLabel("Gatherers",     String.valueOf(t.getGathererCount())),
                statLabel("Artists",       String.valueOf(t.getArtistCount())),
                statLabel("Shamans",       t.getShamanCount() + "  stars: " + t.getShamanStars() ),
                statLabel("Inventors",     t.getInventorCount() + "  distinct: " + t.getDistinctInventorIconCount()),
                statLabel("Builders",      t.getBuilderCount() + "  discount: " + t.getBuildersDiscount()),
                statLabel("Buildings PP",  String.valueOf(t.getBuildingsPP()))
        );

        if (!t.getBuildings().isEmpty()) {
            Label buildTitle = new Label("Buildings:");
            buildTitle.getStyleClass().add("tribe-section-label");
            panel.getChildren().add(buildTitle);
            for (ClientBuilding b : t.getBuildings()) {
                Label bl = new Label("  •  " + b.getCliDetails() + "   PP: " + b.getPP());
                bl.getStyleClass().add("tribe-building-label");
                panel.getChildren().add(bl);
            }
        }
    }

    private Label statLabel(String key, String value) {
        Label l = new Label(key + ":   " + value);
        l.getStyleClass().add("tribe-stat-label");
        return l;
    }

    // ─────────────────────────────────────────────────────────
    // Helper: costruisce la ImageView di una carta dato l'id
    // Cerca in /images/Cards/<id>.png — adatta il path al tuo progetto
    // ─────────────────────────────────────────────────────────
    private ImageView buildCardView(int cardId) {
        ImageView iv = new ImageView();
        iv.setFitWidth(100);
        iv.setFitHeight(145);
        iv.setPreserveRatio(true);
        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Front/card_"
                + String.format("%03d", cardId) + ".png";
        System.out.println("Trying to load: " + path);
        var stream = getClass().getResourceAsStream(path);
        System.out.println("Stream is: " + stream);
        if (stream != null) iv.setImage(new Image(stream));
        return iv;
    }

    // ─────────────────────────────────────────────────────────
    // Helper: costruisce la ImageView di un offer tile
    // Cerca in /images/OfferTiles/<id>.png
    // ─────────────────────────────────────────────────────────
    private ImageView buildOfferTileView(ClientOfferTile tile) {
        ImageView iv = new ImageView();
        iv.setFitWidth(85);
        iv.setFitHeight(120);
        iv.setPreserveRatio(true);
        String path = "/it/polimi/ingsw/is26am41/Images/OfferTiles/Front/offer_"
                + tile.getId() + ".png";
        try {
            var stream = getClass().getResourceAsStream(path);
            if (stream != null) iv.setImage(new Image(stream));
        } catch (Exception e) { }
        return iv;
    }

    @FXML
    private void onInfoClicked() {
        boolean opening = !recapPanel.isVisible();
        recapPanel.setVisible(opening);
        recapPanel.setManaged(opening);
    }
}