package it.polimi.ingsw.is26am41.View.GUI.helpers;

import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import javafx.scene.control.ListCell;

//ListCell è una classe di javafx che rappresenta una singola riga di ListView, la estendo per personalizzarla

public class GameInfoCell extends ListCell<GameInfo> {

    /**
     * Updates the cell content according to the specified game information.
     *
     * @param item game information associated with this cell
     * @param empty whether the cell is empty
     */
    @Override
    protected void updateItem(GameInfo item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            setText("Game #" + item.gameId()
                    + "  —  Players: " + item.currentPlayers()
                    + "/" + item.finalPlayers()
                   );

            setMouseTransparent(false);
            setDisable(false);
        }
    }
}