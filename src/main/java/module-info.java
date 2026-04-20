module it.polimi.ingsw.is26am41 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;
    requires com.google.gson;
    requires java.rmi;
    requires java.desktop;

    opens it.polimi.ingsw.is26am41 to javafx.fxml;
    exports it.polimi.ingsw.is26am41;
    exports it.polimi.ingsw.is26am41.trash;
    opens it.polimi.ingsw.is26am41.trash to javafx.fxml;
    exports it.polimi.ingsw.is26am41.View;
    opens it.polimi.ingsw.is26am41.View to javafx.fxml;
    exports it.polimi.ingsw.is26am41.Client;
    opens it.polimi.ingsw.is26am41.Client to javafx.fxml;
}