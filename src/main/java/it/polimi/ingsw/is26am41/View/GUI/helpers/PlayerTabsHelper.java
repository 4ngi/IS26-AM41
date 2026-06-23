package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientBuilding;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import it.polimi.ingsw.is26am41.View.GUI.Utils.CardTooltipText;
import it.polimi.ingsw.is26am41.View.GUI.Utils.TribeTooltipText;
import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

public class PlayerTabsHelper {

    private final HBox playerTabsContainer;
    private HBox tribeSidePanel;
    private VBox myTribePanel;
    private StackPane overlayHost;
    private StackPane previewOverlay;

    private VBox activeTooltip;
    private PauseTransition tooltipDelay;

    private static final double TRIBE_TOOLTIP_WIDTH = 220;
    private static final double TRIBE_TOOLTIP_MAX_HEIGHT = 130;

    private enum TooltipPlacement {
        MY_TRIBE,
        OPPONENT_TRIBE
    }

    /**
     * Creates the helper responsible for rendering player tribe panels.
     *
     * @param playerTabsContainer container holding the player tabs
     */
    public PlayerTabsHelper(HBox playerTabsContainer) {
        this.playerTabsContainer = playerTabsContainer;
    }

    /**
     * Sets the container used to display opponent tribe panels.
     *
     * @param tribeSidePanel container for opponent tribe information
     */
    public void setTribeSidePanel(HBox tribeSidePanel) {
        this.tribeSidePanel = tribeSidePanel;
    }

    /**
     * Sets the container used to display the local player's tribe panel.
     *
     * @param p container for the local player's tribe information
     */
    public void setMyTribePanel(VBox p) {
        this.myTribePanel = p;
    }

    /**
     * Sets the overlay host used to display tooltips and previews.
     *
     * @param host overlay container associated with the game board
     */
    public void setOverlayHost(StackPane host) {
        this.overlayHost = host;
    }

    /**
     * Updates the local and opponent tribe panels using the current player data.
     *
     * @param players players whose tribe information must be displayed
     * @param currentPlayer nickname of the player whose turn is active
     * @param myNickname nickname of the local player
     */
    public void update(List<ClientPlayer> players,
                       String currentPlayer,
                       String myNickname) {
        if (tribeSidePanel == null || myTribePanel == null) {
            return;
        }

        hideTribeTooltip();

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

    /**
     * Builds the detailed tribe section for the local player.
     *
     * @param player local player whose tribe is displayed
     * @param currentPlayer nickname of the player whose turn is active
     * @return section containing the local player's tribe information
     */
    private VBox buildMyTribeSection(ClientPlayer player, String currentPlayer) {
        ClientPlayer.ClientTribe tribe = player.getTribe();

        VBox section = new VBox(10);
        section.getStyleClass().add("my-tribe-section");
        section.setPadding(new Insets(18, 12, 20, 12));


        if (player.getNickname().equals(currentPlayer)) {
            section.getStyleClass().add("opponent-tribe-current");
        }

        HBox title = buildTribeTitle(player, "my-tribe-title");

        Region titleSpacer = new Region();
        titleSpacer.setPrefHeight(14);
        titleSpacer.setMinHeight(14);
        titleSpacer.setMaxHeight(14);

        HBox topStats = new HBox(8);
        topStats.setAlignment(javafx.geometry.Pos.CENTER);
        topStats.getChildren().addAll(
                buildStatBox("pp", player.getPP(), TooltipPlacement.MY_TRIBE),
                buildStatBox("food", player.getFood(), TooltipPlacement.MY_TRIBE),
                buildStatBox("characters", tribe.getTotCount(), TooltipPlacement.MY_TRIBE)
        );

        VBox characterGrid = new VBox(6);
        characterGrid.setAlignment(javafx.geometry.Pos.CENTER);

        HBox firstCharacterRow = new HBox(12);
        firstCharacterRow.setAlignment(javafx.geometry.Pos.CENTER);
        firstCharacterRow.getChildren().addAll(
                buildTribeMetric("hunter", tribe.getHunterCount(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("gatherer", tribe.getGathererCount(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("builder", tribe.getBuilderCount(), TooltipPlacement.MY_TRIBE)
        );

        HBox secondCharacterRow = new HBox(12);
        secondCharacterRow.setAlignment(javafx.geometry.Pos.CENTER);
        secondCharacterRow.getChildren().addAll(
                buildTribeMetric("shaman", tribe.getShamanCount(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("artist", tribe.getArtistCount(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("inventor", tribe.getInventorCount(), TooltipPlacement.MY_TRIBE)
        );

        characterGrid.getChildren().addAll(firstCharacterRow, secondCharacterRow);

        HBox bonuses = new HBox(8);
        bonuses.setAlignment(javafx.geometry.Pos.CENTER);
        bonuses.getChildren().addAll(
                buildTribeMetric("builder-discount", tribe.getBuildersDiscount(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("shaman-stars", tribe.getShamanStars(), TooltipPlacement.MY_TRIBE),
                buildTribeMetric("inventor-symbols", tribe.getDistinctInventorIconCount(), TooltipPlacement.MY_TRIBE)
        );

        section.getChildren().addAll(
                title,
                titleSpacer,
                topStats,
                buildTribeDivider(),
                characterGrid,
                buildTribeDivider(),
                bonuses,
                buildTribeDivider(),
                buildMyBuildingsSection(tribe)
        );

        return section;
    }

    /**
     * Builds the compact tribe section for an opponent.
     *
     * @param player opponent whose tribe is displayed
     * @param currentPlayer nickname of the player whose turn is active
     * @return section containing the opponent's tribe information
     */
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

        HBox topStats = new HBox(8);
        topStats.setAlignment(javafx.geometry.Pos.CENTER);
        topStats.getChildren().addAll(
                buildStatBox("pp", player.getPP(), TooltipPlacement.OPPONENT_TRIBE),
                buildStatBox("food", player.getFood(), TooltipPlacement.OPPONENT_TRIBE),
                buildStatBox("characters", tribe.getTotCount(), TooltipPlacement.OPPONENT_TRIBE)
        );

        HBox characters = new HBox(6);
        characters.setAlignment(javafx.geometry.Pos.CENTER);
        characters.getChildren().addAll(
                buildCompactTribeMetric("hunter", tribe.getHunterCount(), TooltipPlacement.OPPONENT_TRIBE),
                buildCompactTribeMetric("gatherer", tribe.getGathererCount(), TooltipPlacement.OPPONENT_TRIBE),
                buildCompactTribeMetric("builder", tribe.getBuilderCount(), TooltipPlacement.OPPONENT_TRIBE),
                buildCompactTribeMetric("shaman", tribe.getShamanCount(), TooltipPlacement.OPPONENT_TRIBE),
                buildCompactTribeMetric("artist", tribe.getArtistCount(), TooltipPlacement.OPPONENT_TRIBE),
                buildCompactTribeMetric("inventor", tribe.getInventorCount(), TooltipPlacement.OPPONENT_TRIBE)
        );

        HBox bonuses = new HBox(8);
        bonuses.setAlignment(javafx.geometry.Pos.CENTER);
        bonuses.getChildren().addAll(
                buildTribeMetric("builder-discount", tribe.getBuildersDiscount(), TooltipPlacement.OPPONENT_TRIBE),
                buildTribeMetric("shaman-stars", tribe.getShamanStars(), TooltipPlacement.OPPONENT_TRIBE),
                buildTribeMetric("inventor-symbols", tribe.getDistinctInventorIconCount(), TooltipPlacement.OPPONENT_TRIBE)
        );

        card.getChildren().addAll(
                title,
                topStats,
                characters,
                bonuses,
                buildOpponentBuildingsSection(tribe)
        );

        return card;
    }

    /**
     * Builds the title row containing a player's nickname and totem indicator.
     *
     * @param player player represented by the title
     * @param titleStyleClass style class applied to the nickname label
     * @return title row for the specified player
     */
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

    /**
     * Builds a statistic box with an icon, value, and tooltip.
     *
     * @param type statistic type used to configure the visual style
     * @param value statistic value to display
     * @param placement placement strategy for the tooltip
     * @return statistic box configured for the specified data
     */
    private VBox buildStatBox(String type, int value, TooltipPlacement placement) {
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
        installTribeTooltip(box, type, value, placement);

        return box;
    }

    /**
     * Builds a full-size tribe metric with an icon, value, and tooltip.
     *
     * @param type metric type used to configure the visual style
     * @param value metric value to display
     * @param placement placement strategy for the tooltip
     * @return full-size metric configured for the specified data
     */
    private VBox buildTribeMetric(String type, int value, TooltipPlacement placement) {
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
        installTribeTooltip(metric, type, value, placement);

        return metric;
    }

    /**
     * Builds a compact tribe metric with an icon, value, and tooltip.
     *
     * @param type metric type used to configure the visual style
     * @param value metric value to display
     * @param placement placement strategy for the tooltip
     * @return compact metric configured for the specified data
     */
    private VBox buildCompactTribeMetric(String type, int value, TooltipPlacement placement) {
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
        installTribeTooltip(metric, type, value, placement);

        return metric;
    }

    /**
     * Installs delayed tooltip interactions on a tribe information node.
     *
     * @param source node that triggers the tooltip
     * @param type tribe statistic or metric type
     * @param value displayed value associated with the tooltip
     * @param placement placement strategy for the tooltip
     */
    private void installTribeTooltip(VBox source, String type, int value, TooltipPlacement placement) {
        source.setPickOnBounds(true);

        source.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            if (tooltipDelay != null) {
                tooltipDelay.stop();
            }

            tooltipDelay = new PauseTransition(Duration.millis(800));
            tooltipDelay.setOnFinished(ev -> showTribeTooltip(source, type, value, placement));
            tooltipDelay.play();
        });

        source.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            if (tooltipDelay != null) {
                tooltipDelay.stop();
            }
            hideTribeTooltip();
        });
    }

    /**
     * Displays the tooltip associated with a building card.
     *
     * @param source building card node that triggered the tooltip
     * @param text title and description to display
     * @param compact whether the source belongs to a compact opponent section
     */
    private void showBuildingTooltip(StackPane source,
                                     CardTooltipText.TooltipText text,
                                     boolean compact) {
        hideTribeTooltip();
        if (overlayHost == null) return;

        Label title = new Label(text.title());
        title.getStyleClass().add("mesos-tooltip-title");
        title.setWrapText(true);
        title.setMaxWidth(TRIBE_TOOLTIP_WIDTH);

        Label description = new Label(text.description());
        description.getStyleClass().add("mesos-tooltip-description");
        description.setWrapText(true);
        description.setMaxWidth(TRIBE_TOOLTIP_WIDTH);

        VBox tooltip = new VBox(5, title, description);
        tooltip.getStyleClass().add("mesos-tribe-tooltip");
        tooltip.setMaxWidth(TRIBE_TOOLTIP_WIDTH + 20);
        tooltip.setMaxHeight(180);
        tooltip.setMouseTransparent(true);

        overlayHost.getChildren().add(tooltip);

        Bounds bounds = source.localToScene(source.getBoundsInLocal());
        Point2D topLeft = overlayHost.sceneToLocal(bounds.getMinX(), bounds.getMinY());

        if (compact) {
            tooltip.setTranslateX(topLeft.getX() + 18 - overlayHost.getWidth() / 2);
            tooltip.setTranslateY(topLeft.getY() - 150 - overlayHost.getHeight() / 2);
        } else {
            tooltip.setTranslateX(topLeft.getX() - TRIBE_TOOLTIP_WIDTH - 6 - overlayHost.getWidth() / 2);
            tooltip.setTranslateY(topLeft.getY() + 12 - overlayHost.getHeight() / 2);
        }

        activeTooltip = tooltip;
    }

    /**
     * Displays the tooltip associated with a tribe statistic or metric.
     *
     * @param source node that triggered the tooltip
     * @param type tribe statistic or metric type
     * @param value displayed value associated with the tooltip
     * @param placement placement strategy for the tooltip
     */
    private void showTribeTooltip(VBox source, String type, int value, TooltipPlacement placement) {
        hideTribeTooltip();
        if (overlayHost == null) return;

        TribeTooltipText.TooltipText text = TribeTooltipText.get(type, value);

        Label title = new Label(text.title());
        title.getStyleClass().add("mesos-tooltip-title");
        title.setWrapText(true);
        title.setMaxWidth(TRIBE_TOOLTIP_WIDTH);

        Label description = new Label(text.description());
        description.getStyleClass().add("mesos-tooltip-description");
        description.setWrapText(true);
        description.setMaxWidth(TRIBE_TOOLTIP_WIDTH);

        VBox tooltip = new VBox(5, title, description);
        tooltip.getStyleClass().add("mesos-tribe-tooltip");
        tooltip.setMaxWidth(TRIBE_TOOLTIP_WIDTH + 20);
        tooltip.setMaxHeight(TRIBE_TOOLTIP_MAX_HEIGHT);
        tooltip.setMouseTransparent(true);

        overlayHost.getChildren().add(tooltip);

        Bounds bounds = source.localToScene(source.getBoundsInLocal());

        Point2D topLeft = overlayHost.sceneToLocal(bounds.getMinX(), bounds.getMinY());
        Point2D topRight = overlayHost.sceneToLocal(bounds.getMaxX(), bounds.getMinY());

        if (placement == TooltipPlacement.MY_TRIBE) {
            // A sinistra dell'icona, stessa altezza
            tooltip.setTranslateX(topLeft.getX() - TRIBE_TOOLTIP_WIDTH + 70 - overlayHost.getWidth() / 2);
            tooltip.setTranslateY(topLeft.getY() + 15 - overlayHost.getHeight() / 2);
        } else {
            // Sopra l'icona, stessa X
            tooltip.setTranslateX(topLeft.getX() + 30 - overlayHost.getWidth() / 2);
            tooltip.setTranslateY(topLeft.getY() - TRIBE_TOOLTIP_MAX_HEIGHT + 70 - overlayHost.getHeight() / 2);
        }

        activeTooltip = tooltip;
    }

    /**
     * Removes the currently displayed tribe or building tooltip, if present.
     */
    private void hideTribeTooltip() {
        if (activeTooltip != null && overlayHost != null) {
            overlayHost.getChildren().remove(activeTooltip);
            activeTooltip = null;
        }
    }

    /**
     * Builds the building section displayed for the local player's tribe.
     *
     * @param tribe tribe whose buildings are displayed
     * @return section containing the tribe's building cards
     */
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

    /**
     * Builds the compact building section displayed for an opponent tribe.
     *
     * @param tribe tribe whose buildings are displayed
     * @return compact section containing the tribe's building cards
     */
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

    /**
     * Builds a visual divider for a tribe information section.
     *
     * @return divider node for tribe panels
     */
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

    /**
     * Builds a slot used to display a tribe building card.
     *
     * @param building building represented by the slot
     * @param compact whether the slot belongs to an opponent section
     * @return slot containing the building card image and interactions
     */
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

            CardTooltipText.TooltipText text = CardTooltipText.get(building.getCardId());

            slot.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
                if (tooltipDelay != null) {
                    tooltipDelay.stop();
                }

                tooltipDelay = new PauseTransition(Duration.millis(800));
                tooltipDelay.setOnFinished(ev -> showBuildingTooltip(slot, text, compact));
                tooltipDelay.play();
            });

            slot.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
                if (tooltipDelay != null) {
                    tooltipDelay.stop();
                }
                hideTribeTooltip();
            });
        }

        return slot;
    }

    /**
     * Displays an enlarged preview of a building card image.
     *
     * @param cardImage image to display in the preview overlay
     */
    private void showPreview(Image cardImage) {
        if (overlayHost == null || previewOverlay != null) return;

        ImageView big = new ImageView(cardImage);
        big.setPreserveRatio(true);
        big.setFitWidth(200);

        StackPane panel = new StackPane(big);
        panel.getStyleClass().add("building-preview-panel");
        panel.setMaxWidth(Region.USE_PREF_SIZE);
        panel.setMaxHeight(Region.USE_PREF_SIZE);

        previewOverlay = new StackPane(panel);
        previewOverlay.getStyleClass().add("building-preview-overlay");
        previewOverlay.setMouseTransparent(true);

        StackPane.setAlignment(previewOverlay, javafx.geometry.Pos.CENTER_RIGHT);
        previewOverlay.setTranslateX(-20);

        overlayHost.getChildren().add(previewOverlay);
    }

    /**
     * Removes the currently displayed building preview, if present.
     */
    private void hidePreview() {
        if (overlayHost != null && previewOverlay != null) {
            overlayHost.getChildren().remove(previewOverlay);
            previewOverlay = null;
        }
    }

    /**
     * Returns the color associated with a game totem.
     *
     * @param totem game totem whose color is requested
     * @return hexadecimal color associated with the specified totem
     */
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