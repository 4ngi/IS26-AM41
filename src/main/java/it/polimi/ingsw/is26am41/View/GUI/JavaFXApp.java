package it.polimi.ingsw.is26am41.View.GUI;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import it.polimi.ingsw.is26am41.View.GUI.controllers.BoardController;
import it.polimi.ingsw.is26am41.View.GUI.controllers.LoginController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class JavaFXApp extends Application {

    private static VirtualServer appServer;
    private static ClientModel appModel;
    private static GUIView view;
    private static Stage appStage;

    public JavaFXApp() {
    }

    public static void setServer(VirtualServer s) {
        appServer = s;
    }

    public static void setModel(ClientModel m) {
        appModel = m;
    }

    public static void setView(GUIView v) {
        view = v;
    }

    public static Stage getStage() { return appStage; }

    @Override
    public void start(Stage stage) throws Exception {
        appStage = stage; // save stage
        if (appModel != null) {
            appModel.registerObserver(view);
        }

        URL fxml = JavaFXApp.class.getResource(
                "/it/polimi/ingsw/is26am41/fxml/login.fxml"
        );

        System.out.println(fxml);

        FXMLLoader loader = new FXMLLoader(fxml);
        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.setStage(stage);
        controller.setHandler(view);

        stage.setOnCloseRequest(e -> { Platform.exit(); System.exit(0); });

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("MESOS");
        stage.setMaximized(true);
        stage.show();
    }


}