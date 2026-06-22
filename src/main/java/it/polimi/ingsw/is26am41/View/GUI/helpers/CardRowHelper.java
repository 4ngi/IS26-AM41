package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientBuilding;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientCardRow;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientOfferTile;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import it.polimi.ingsw.is26am41.View.GUI.Utils.CardTooltipText;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class CardRowHelper {

    private final HBox zoneUpperLeft, zoneUpperCenter, zoneUpperRight;
    private final HBox zoneLowerLeft, zoneLowerCenter, zoneLowerRight;
    private final ReadOnlyDoubleProperty boardWidth;
    private final StackPane boardRoot;

    private GUIActionsHandler handler;
    private String myNickname;
    private String currentPlayer;
    private String requiredAction = "";
    private List<ClientOfferTile> lastOfferTrack = List.of();

    private ClientCardRow lastUpperRow;
    private ClientCardRow lastLowerRow;

    private VBox activeTooltip;
    private PauseTransition tooltipDelay;

    public CardRowHelper(HBox upperLeft, HBox upperCenter, HBox upperRight,
                         HBox lowerLeft, HBox lowerCenter, HBox lowerRight,
                         ReadOnlyDoubleProperty boardWidth,
                         StackPane boardRoot) {
        this.zoneUpperLeft   = upperLeft;
        this.zoneUpperCenter = upperCenter;
        this.zoneUpperRight  = upperRight;
        this.zoneLowerLeft   = lowerLeft;
        this.zoneLowerCenter = lowerCenter;
        this.zoneLowerRight  = lowerRight;
        this.boardWidth      = boardWidth;
        this.boardRoot       = boardRoot;
    }

    public void setHandler(GUIActionsHandler h)            { this.handler = h; }
    public void setMyNickname(String n)                    { this.myNickname = n; }
    public void setCurrentPlayer(String cp)                { this.currentPlayer = cp; }
    public void setRequiredAction(String ra)               { this.requiredAction = ra; }
    public void setLastOfferTrack(List<ClientOfferTile> t) { this.lastOfferTrack = t; }

    public String getRequiredAction() {
        return requiredAction;
    }

    public void refresh() {
        hideTooltip();
        if (lastUpperRow != null) updateUpperRow(lastUpperRow);
        if (lastLowerRow != null) updateLowerRow(lastLowerRow);
    }

    public void updateUpperRow(ClientCardRow row) {
        lastUpperRow = row;
        boolean canPick = canPickFromRow(true);

        zoneUpperCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : new ArrayList<>(row.getCharacters())) {
            zoneUpperCenter.getChildren().add(buildCardNode(c.getId(), canPick));
        }
        boolean hasCharacters = !row.getCharacters().isEmpty();
        zoneUpperCenter.setVisible(hasCharacters);
        zoneUpperCenter.setManaged(hasCharacters);

        zoneUpperLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : new ArrayList<>(row.getEvents())) {
            zoneUpperLeft.getChildren().add(buildCardNode(e.getId(), false));
        }
        for (ClientCardRow.ClientEventRow s : new ArrayList<>(row.getSustenances())) {
            zoneUpperLeft.getChildren().add(buildCardNode(s.getId(), false));
        }
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneUpperLeft.setVisible(hasEvents);
        zoneUpperLeft.setManaged(hasEvents);

        zoneUpperRight.getChildren().clear();
        for (ClientBuilding b : new ArrayList<>(row.getBuildings())) {
            zoneUpperRight.getChildren().add(buildCardNode(b.getId(), canPick));
        }
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneUpperRight.setVisible(hasBuildings);
        zoneUpperRight.setManaged(hasBuildings);
    }

    public void updateLowerRow(ClientCardRow row) {
        lastLowerRow = row;
        boolean canPick = canPickFromRow(false);

        zoneLowerCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : new ArrayList<>(row.getCharacters())) {
            zoneLowerCenter.getChildren().add(buildCardNode(c.getId(), canPick));
        }
        boolean hasCharacters = !row.getCharacters().isEmpty();
        zoneLowerCenter.setVisible(hasCharacters);
        zoneLowerCenter.setManaged(hasCharacters);

        zoneLowerLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : new ArrayList<>(row.getEvents())) {
            zoneLowerLeft.getChildren().add(buildCardNode(e.getId(), false));
        }
        for (ClientCardRow.ClientEventRow s : new ArrayList<>(row.getSustenances())) {
            zoneLowerLeft.getChildren().add(buildCardNode(s.getId(), false));
        }
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneLowerLeft.setVisible(hasEvents);
        zoneLowerLeft.setManaged(hasEvents);

        zoneLowerRight.getChildren().clear();
        for (ClientBuilding b : new ArrayList<>(row.getBuildings())) {
            zoneLowerRight.getChildren().add(buildCardNode(b.getId(), canPick));
        }
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneLowerRight.setVisible(hasBuildings);
        zoneLowerRight.setManaged(hasBuildings);
    }

    private boolean canPickFromRow(boolean upper) {
        if (myNickname == null || !myNickname.equals(currentPlayer)) return false;

        if ("pick extra card".equals(requiredAction)) {
            return upper;
        }

        if (!"pick card".equals(requiredAction)) return false;

        return lastOfferTrack.stream()
                .filter(t -> t.isBusy()
                        && t.getPlayer() != null
                        && myNickname.equals(t.getPlayer().getNickname()))
                .findFirst()
                .map(t -> t.getRemainingPicks(upper) > 0)
                .orElse(false);
    }

    private StackPane buildCardNode(int cardId, boolean canPick) {
        ImageView iv = buildCardView(cardId);

        StackPane wrapper = new StackPane(iv);
        wrapper.setPickOnBounds(true);

        wrapper.prefWidthProperty().bind(iv.fitWidthProperty());
        wrapper.minWidthProperty().bind(iv.fitWidthProperty());
        wrapper.maxWidthProperty().bind(iv.fitWidthProperty());

        wrapper.prefHeightProperty().bind(iv.fitWidthProperty().multiply(1.42));
        wrapper.minHeightProperty().bind(iv.fitWidthProperty().multiply(1.42));
        wrapper.maxHeightProperty().bind(iv.fitWidthProperty().multiply(1.42));

        CardTooltipText.TooltipText text = CardTooltipText.get(cardId);

        wrapper.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            tooltipDelay = new PauseTransition(Duration.millis(800));
            tooltipDelay.setOnFinished(ev -> showTooltip(wrapper, text));
            tooltipDelay.play();
        });
        wrapper.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            if (tooltipDelay != null) {
                tooltipDelay.stop();
            }
            hideTooltip();
        });

        if (canPick) {
            addClickHandler(wrapper, iv, cardId);
        }

        return wrapper;
    }

    private void showTooltip(StackPane source, CardTooltipText.TooltipText text) {        hideTooltip();

        Label title = new Label(text.title());
        title.getStyleClass().add("mesos-tooltip-title");
        title.setWrapText(true);
        title.setMaxWidth(270);

        Label description = new Label(text.description());
        description.getStyleClass().add("mesos-tooltip-description");
        description.setWrapText(true);
        description.setMaxWidth(270);

        VBox tooltip = new VBox(7, title, description);
        tooltip.getStyleClass().add("mesos-custom-tooltip");
        tooltip.setMaxWidth(300);
        tooltip.setMaxHeight(180);
        tooltip.setMouseTransparent(true);

        boardRoot.getChildren().add(tooltip);

        Bounds boundsInScene = source.localToScene(source.getBoundsInLocal());

        Point2D bottomRightInBoard = boardRoot.sceneToLocal(
                boundsInScene.getMaxX(),
                boundsInScene.getMaxY()
        );

        tooltip.setTranslateX(bottomRightInBoard.getX() + 100 - boardRoot.getWidth() / 2);
        tooltip.setTranslateY(bottomRightInBoard.getY() + 75 - boardRoot.getHeight() / 2);
        activeTooltip = tooltip;
    }

    private void hideTooltip() {
        if (activeTooltip != null) {
            boardRoot.getChildren().remove(activeTooltip);
            activeTooltip = null;
        }
    }

    private void addClickHandler(StackPane wrapper, ImageView iv, int cardId) {
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(100), iv);
        scaleIn.setToX(1.06);
        scaleIn.setToY(1.06);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), iv);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        wrapper.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> scaleIn.playFromStart());
        wrapper.addEventHandler(MouseEvent.MOUSE_EXITED, e -> scaleOut.playFromStart());

        wrapper.setOnMouseClicked(e -> {
            e.consume();
            wrapper.setOnMouseClicked(null);
            if (handler != null) {
                handler.handlePickCard(cardId);
            }
        });

        wrapper.setStyle("-fx-cursor: hand;");
    }

    private ImageView buildCardView(int cardId) {
        ImageView iv = new ImageView();

        iv.fitWidthProperty().bind(boardWidth.multiply(0.065));
        iv.setPreserveRatio(true);

        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Front/card_"
                + String.format("%03d", cardId) + ".png";

        var stream = getClass().getResourceAsStream(path);
        if (stream != null) {
            iv.setImage(new Image(stream));
        }

        return iv;
    }
}