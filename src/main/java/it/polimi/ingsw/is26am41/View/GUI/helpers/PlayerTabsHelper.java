package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientBuilding;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientPlayer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class PlayerTabsHelper {

    private final HBox playerTabsContainer;

    public PlayerTabsHelper(HBox playerTabsContainer) {
        this.playerTabsContainer = playerTabsContainer;
    }

    // ─────────────────────────────────────────────────────────
    // Aggiorna i tab in fondo alla board
    // ─────────────────────────────────────────────────────────
    public void update(List<ClientPlayer> players, String currentPlayer) {
        playerTabsContainer.getChildren().clear();

        for (ClientPlayer p : players) {
            String bgColor = "-fx-background-color: " + totemColor(p.getTotem()) + ";";

            Label name = new Label(p.getNickname());
            name.getStyleClass().add("player-tab-label");
            Label stats = new Label("PP: " + p.getPP() + "  Food: " + p.getFood());
            stats.getStyleClass().add("tribe-stat-label");
            VBox header = new VBox(2, name, stats);

            VBox panel = new VBox(6);
            panel.getStyleClass().add("tribe-panel-inner");
            panel.setStyle(bgColor);
            panel.setVisible(false);
            panel.setManaged(false);
            fillTribePanel(panel, p);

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
            wrapper.setAlignment(Pos.BOTTOM_LEFT);
            wrapper.getChildren().add(tab);
            playerTabsContainer.getChildren().add(wrapper);
        }
    }

    // ─────────────────────────────────────────────────────────
    // Helpers privati
    // ─────────────────────────────────────────────────────────
    private void fillTribePanel(VBox panel, ClientPlayer p) {
        ClientPlayer.ClientTribe t = p.getTribe();

        Label title = new Label(p.getNickname());
        title.getStyleClass().add("tribe-popup-title");

        Region sep = new Region();
        sep.getStyleClass().add("tribe-popup-separator");
        sep.setMaxWidth(Double.MAX_VALUE);

        panel.getChildren().addAll(
                title, sep,
                statLabel("Food",         String.valueOf(p.getFood())),
                statLabel("PP",           String.valueOf(p.getPP())),
                statLabel("Hunters",      String.valueOf(t.getHunterCount())),
                statLabel("Gatherers",    String.valueOf(t.getGathererCount())),
                statLabel("Artists",      String.valueOf(t.getArtistCount())),
                statLabel("Shamans",      t.getShamanCount() + "  stars: " + t.getShamanStars()),
                statLabel("Inventors",    t.getInventorCount() + "  distinct: " + t.getDistinctInventorIconCount()),
                statLabel("Builders",     t.getBuilderCount() + "  discount: " + t.getBuildersDiscount()),
                statLabel("Buildings PP", String.valueOf(t.getBuildingsPP()))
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
}