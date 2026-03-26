module it.polimi.ingsw.is26am41 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;


    opens it.polimi.ingsw.is26am41 to javafx.fxml;
    exports it.polimi.ingsw.is26am41;
}