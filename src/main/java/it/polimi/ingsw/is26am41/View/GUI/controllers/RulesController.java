package it.polimi.ingsw.is26am41.View.GUI.controllers;

import it.polimi.ingsw.is26am41.View.GUI.GUIActionsHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class RulesController {

    @FXML private VBox pagesContainer;
    @FXML private ScrollPane scrollPane;

    private Stage stage;
    private GUIActionsHandler handler;

    public void setStage(Stage s)               { this.stage = s; }
    public void setHandler(GUIActionsHandler h) { this.handler = h; }

    @FXML
    public void initialize() {
        // Pagina 1 — sola
        pagesContainer.getChildren().add(buildPage(1, 900));

        // Pagine 2-3 affiancate
        pagesContainer.getChildren().add(buildPagePair(2, 3));

        // Pagine 4-5 affiancate
        pagesContainer.getChildren().add(buildPagePair(4, 5));

        // Pagine 6-7 affiancate
        pagesContainer.getChildren().add(buildPagePair(6, 7));

        // Pagina 8 — sola
        pagesContainer.getChildren().add(buildPage(8, 900));

        // ── Zoom ──────────────────────────────────────────────

        // Il Group permette lo zoom con pivot corretto;
        // lo StackPane con fitToWidth=true centra automaticamente senza calcoli manuali.
        javafx.scene.Group zoomGroup = new javafx.scene.Group(pagesContainer);

        StackPane wrapper = new StackPane(zoomGroup);
        wrapper.setAlignment(Pos.CENTER);

        scrollPane.setContent(wrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);

        final double[] scale = {1.0};
        final double MIN_SCALE = 0.5;
        final double MAX_SCALE = 3.0;

        // Pinch trackpad Mac — zoom centrato sul punto del gesto
        zoomGroup.addEventFilter(javafx.scene.input.ZoomEvent.ZOOM, e -> {
            double oldScale = scale[0];
            scale[0] = Math.max(MIN_SCALE, Math.min(scale[0] * e.getZoomFactor(), MAX_SCALE));
            double factor = scale[0] / oldScale;

            // Pivot nel punto del mouse
            double mouseX = e.getX();
            double mouseY = e.getY();

            pagesContainer.setScaleX(scale[0]);
            pagesContainer.setScaleY(scale[0]);

            // Correggi il translate per mantenere il fuoco sul mouse
            double deltaX = (mouseX - pagesContainer.getBoundsInParent().getWidth() / 2) * (factor - 1);
            double deltaY = (mouseY - pagesContainer.getBoundsInParent().getHeight() / 2) * (factor - 1);

            double newTransX = clampTranslate(pagesContainer.getTranslateX() - deltaX,
                    pagesContainer, scale[0], scrollPane, true);
            double newTransY = clampTranslate(pagesContainer.getTranslateY() - deltaY,
                    pagesContainer, scale[0], scrollPane, false);

            pagesContainer.setTranslateX(newTransX);
            pagesContainer.setTranslateY(newTransY);

            e.consume();
        });

        // Ctrl+scroll
        scrollPane.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, e -> {
            if (e.isControlDown()) {
                double oldScale = scale[0];
                double delta = e.getDeltaY() > 0 ? 1.1 : 0.9;
                scale[0] = Math.max(MIN_SCALE, Math.min(scale[0] * delta, MAX_SCALE));
                double factor = scale[0] / oldScale;

                double mouseX = e.getX();
                double mouseY = e.getY();

                pagesContainer.setScaleX(scale[0]);
                pagesContainer.setScaleY(scale[0]);

                double deltaX = (mouseX - pagesContainer.getBoundsInParent().getWidth() / 2) * (factor - 1);
                double deltaY = (mouseY - pagesContainer.getBoundsInParent().getHeight() / 2) * (factor - 1);

                pagesContainer.setTranslateX(clampTranslate(pagesContainer.getTranslateX() - deltaX,
                        pagesContainer, scale[0], scrollPane, true));
                pagesContainer.setTranslateY(clampTranslate(pagesContainer.getTranslateY() - deltaY,
                        pagesContainer, scale[0], scrollPane, false));

                e.consume();
            }
        });
    }

    @FXML
    private void onBack() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/is26am41/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(handler);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
    }

    // ─────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────
    private ImageView buildPage(int pageNum, double width) {
        String path = "/it/polimi/ingsw/is26am41/Images/Rules/Rules-"
                + pageNum + ".png";
        var stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            System.out.println("Not found: " + path);
            return new ImageView();
        }
        ImageView iv = new ImageView(new Image(stream));
        iv.setFitWidth(width);
        iv.setPreserveRatio(true);
        return iv;
    }

    private HBox buildPagePair(int page1, int page2) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(buildPage(page1, 445), buildPage(page2, 445));
        return row;
    }

    private double clampTranslate(double newVal, javafx.scene.layout.VBox content,
                                  double scale, javafx.scene.control.ScrollPane sp,
                                  boolean horizontal) {
        double contentSize = horizontal
                ? content.getBoundsInLocal().getWidth() * scale
                : content.getBoundsInLocal().getHeight() * scale;
        double viewportSize = horizontal
                ? sp.getViewportBounds().getWidth()
                : sp.getViewportBounds().getHeight();

        double maxTranslate = Math.max(0, (contentSize - viewportSize) / 2);
        return Math.max(-maxTranslate, Math.min(maxTranslate, newVal));
    }
}