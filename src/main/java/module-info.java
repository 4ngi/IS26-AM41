module it.polimi.ingsw.is26am41 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;
    requires com.google.gson;
    requires java.rmi;
    requires java.desktop;
    requires java.sql;
    requires org.jline;

    opens it.polimi.ingsw.is26am41 to javafx.fxml;
    exports it.polimi.ingsw.is26am41.trash;
    opens it.polimi.ingsw.is26am41.trash to javafx.fxml;
    exports it.polimi.ingsw.is26am41.View;
    opens it.polimi.ingsw.is26am41.View to javafx.fxml;
    exports it.polimi.ingsw.is26am41.Network.Client;
    opens it.polimi.ingsw.is26am41.Network.Client to javafx.fxml;
    exports it.polimi.ingsw.is26am41.Network.Server;
    opens it.polimi.ingsw.is26am41.Network.Server to javafx.fxml;

    opens it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages to com.google.gson;
    opens it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages to com.google.gson;
    opens it.polimi.ingsw.is26am41.Model.Enums to com.google.gson;
    opens it.polimi.ingsw.is26am41.BoardFactory.DTO to com.google.gson;
    opens it.polimi.ingsw.is26am41.Model.Game.Events to com.google.gson;
    opens it.polimi.ingsw.is26am41.Network.SocketMessages to com.google.gson;
    exports it.polimi.ingsw.is26am41.View.GUI;
    opens it.polimi.ingsw.is26am41.View.GUI to javafx.fxml;
    opens it.polimi.ingsw.is26am41.View.GUI.controllers to javafx.fxml;
    opens it.polimi.ingsw.is26am41.css;
    opens it.polimi.ingsw.is26am41.images;
}