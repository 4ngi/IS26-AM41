package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientBuilding;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientCardRow;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientOfferTile;
import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class CardRowHelper {

    private final HBox zoneUpperLeft, zoneUpperCenter, zoneUpperRight;
    private final HBox zoneLowerLeft, zoneLowerCenter, zoneLowerRight;
    private final ReadOnlyDoubleProperty boardWidth;

    private GUIActionsHandler handler;
    private String myNickname;
    private String currentPlayer;
    private String requiredAction = "";
    private List<ClientOfferTile> lastOfferTrack = List.of();

    private ClientCardRow lastUpperRow;
    private ClientCardRow lastLowerRow;

    public CardRowHelper(HBox upperLeft, HBox upperCenter, HBox upperRight,
                         HBox lowerLeft, HBox lowerCenter, HBox lowerRight,
                         ReadOnlyDoubleProperty boardWidth) {
        this.zoneUpperLeft   = upperLeft;
        this.zoneUpperCenter = upperCenter;
        this.zoneUpperRight  = upperRight;
        this.zoneLowerLeft   = lowerLeft;
        this.zoneLowerCenter = lowerCenter;
        this.zoneLowerRight  = lowerRight;
        this.boardWidth      = boardWidth;
    }

    public void setHandler(GUIActionsHandler h)            { this.handler = h; }
    public void setMyNickname(String n)                    { this.myNickname = n; }
    public void setCurrentPlayer(String cp)                { this.currentPlayer = cp; }
    public void setRequiredAction(String ra)               { this.requiredAction = ra; }
    public void setLastOfferTrack(List<ClientOfferTile> t) { this.lastOfferTrack = t; }

    public String getRequiredAction() {
        return requiredAction;
    }

    // ─────────────────────────────────────────────────────────
    // Chiamato da setCurrentPlayer nel BoardController
    // per rieseguire con i click handler aggiornati
    // ─────────────────────────────────────────────────────────
    public void refresh() {
        if (lastUpperRow != null) updateUpperRow(lastUpperRow);
        if (lastLowerRow != null) updateLowerRow(lastLowerRow);
    }

    // ─────────────────────────────────────────────────────────
    // Upper row
    // ─────────────────────────────────────────────────────────
    public void updateUpperRow(ClientCardRow row) {
        lastUpperRow = row;
        boolean canPick = canPickFromRow(true);

        zoneUpperCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : new ArrayList<>(row.getCharacters())) {
            ImageView iv = buildCardView(c.getId());
            if (canPick) addClickHandler(iv, c.getId());
            zoneUpperCenter.getChildren().add(iv);
        }
        boolean hasCharacters = !row.getCharacters().isEmpty();
        zoneUpperCenter.setVisible(hasCharacters);
        zoneUpperCenter.setManaged(hasCharacters);

        zoneUpperLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : new ArrayList<>(row.getEvents()))
            zoneUpperLeft.getChildren().add(buildCardView(e.getId()));
        for (ClientCardRow.ClientEventRow s : new ArrayList<>(row.getSustenances()))
            zoneUpperLeft.getChildren().add(buildCardView(s.getId()));
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneUpperLeft.setVisible(hasEvents);
        zoneUpperLeft.setManaged(hasEvents);

        zoneUpperRight.getChildren().clear();
        for (ClientBuilding b : new ArrayList<>(row.getBuildings())) {
            ImageView iv = buildCardView(b.getId());
            if (canPick) addClickHandler(iv, b.getId());
            zoneUpperRight.getChildren().add(iv);
        }
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneUpperRight.setVisible(hasBuildings);
        zoneUpperRight.setManaged(hasBuildings);
    }

    // ─────────────────────────────────────────────────────────
    // Lower row
    // ─────────────────────────────────────────────────────────
    public void updateLowerRow(ClientCardRow row) {
        lastLowerRow = row;
        boolean canPick = canPickFromRow(false);

        zoneLowerCenter.getChildren().clear();
        for (ClientCardRow.ClientCharacter c : new ArrayList<>(row.getCharacters())) {
            ImageView iv = buildCardView(c.getId());
            if (canPick) addClickHandler(iv, c.getId());
            zoneLowerCenter.getChildren().add(iv);
        }
        boolean hasCharacters = !row.getCharacters().isEmpty();
        zoneLowerCenter.setVisible(hasCharacters);
        zoneLowerCenter.setManaged(hasCharacters);

        zoneLowerLeft.getChildren().clear();
        for (ClientCardRow.ClientEventRow e : new ArrayList<>(row.getEvents()))
            zoneLowerLeft.getChildren().add(buildCardView(e.getId()));
        for (ClientCardRow.ClientEventRow s : new ArrayList<>(row.getSustenances()))
            zoneLowerLeft.getChildren().add(buildCardView(s.getId()));
        boolean hasEvents = !row.getEvents().isEmpty() || !row.getSustenances().isEmpty();
        zoneLowerLeft.setVisible(hasEvents);
        zoneLowerLeft.setManaged(hasEvents);

        zoneLowerRight.getChildren().clear();
        for (ClientBuilding b : new ArrayList<>(row.getBuildings())) {
            ImageView iv = buildCardView(b.getId());
            if (canPick) addClickHandler(iv, b.getId());
            zoneLowerRight.getChildren().add(iv);
        }
        boolean hasBuildings = !row.getBuildings().isEmpty();
        zoneLowerRight.setVisible(hasBuildings);
        zoneLowerRight.setManaged(hasBuildings);
    }

    // ─────────────────────────────────────────────────────────
    // Logica: posso scegliere da questa row?
    // ─────────────────────────────────────────────────────────
    private boolean canPickFromRow(boolean upper) {
        System.out.println("canPickFromRow upper=" + upper
                + " myNickname=" + myNickname
                + " currentPlayer=" + currentPlayer
                + " requiredAction='" + requiredAction + "'"
                + " offerTrackSize=" + lastOfferTrack.size());

        if (myNickname == null || !myNickname.equals(currentPlayer)) {
            System.out.println("→ not my turn");
            return false;
        }
        if (!"pick card".equals(requiredAction)) {
            System.out.println("→ wrong action");
            return false;
        }
        boolean result = lastOfferTrack.stream()
                .filter(t -> t.isBusy() && t.getPlayer().getNickname().equals(myNickname))
                .findFirst()
                .map(t -> t.getRemainingPicks(upper) > 0)
                .orElse(false);
        System.out.println("→ result=" + result);
        return result;
    }

    // ─────────────────────────────────────────────────────────
    // Click + hover su una carta
    // ─────────────────────────────────────────────────────────
    private void addClickHandler(ImageView iv, int cardId) {
        ScaleTransition scaleIn  = new ScaleTransition(Duration.millis(100), iv);
        scaleIn.setToX(1.06); scaleIn.setToY(1.06);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), iv);
        scaleOut.setToX(1.0); scaleOut.setToY(1.0);

        iv.setOnMouseEntered(e -> scaleIn.playFromStart());
        iv.setOnMouseExited(e -> scaleOut.playFromStart());
        iv.setOnMouseClicked(e -> {
            e.consume();
            iv.setOnMouseClicked(null);
            iv.setOnMouseEntered(null);
            iv.setOnMouseExited(null);
            handler.handlePickCard(cardId);
        });
        iv.setStyle("-fx-cursor: hand;");
    }

    // ─────────────────────────────────────────────────────────
    // Build ImageView
    // ─────────────────────────────────────────────────────────
    private ImageView buildCardView(int cardId) {
        ImageView iv = new ImageView();
        iv.fitWidthProperty().bind(boardWidth.multiply(0.065));
        iv.setPreserveRatio(true);
        String path = "/it/polimi/ingsw/is26am41/Images/Cards/Front/card_"
                + String.format("%03d", cardId) + ".png";
        var stream = getClass().getResourceAsStream(path);
        if (stream != null) iv.setImage(new Image(stream));
        return iv;
    }
}