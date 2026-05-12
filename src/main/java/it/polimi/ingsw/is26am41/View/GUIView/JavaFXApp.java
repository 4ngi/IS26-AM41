package it.polimi.ingsw.is26am41.View.GUIView;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Network.Client.VirtualServer;
import it.polimi.ingsw.is26am41.View.GUIView.controllers.LoginController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;

public class JavaFXApp extends Application {

    private static VirtualServer appServer;
    private static ClientModel appModel;
    private static GUIView view;

    public JavaFXApp() {
    } // costruttore vuoto richiesto da JavaFX

    public static void setServer(VirtualServer s) {
        appServer = s;
    }

    public static void setModel(ClientModel m) {
        appModel = m;
    }

    public static void setView(GUIView v) {
        view = v;
    }

    @Override
    public void start(Stage stage) throws Exception {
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
        controller.setHandler(view); // GUIView implementa GUIActionsHandler

        stage.setTitle("MESOS");
        stage.setOnCloseRequest(e -> { Platform.exit(); System.exit(0); });
        stage.setScene(new Scene(root, 400, 280));
        stage.show();
    }


}