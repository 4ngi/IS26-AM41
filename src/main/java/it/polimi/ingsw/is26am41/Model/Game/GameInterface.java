package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlayerNotFoundException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.View.ModelObserver;
import it.polimi.ingsw.is26am41.Network.VirtualView;

public interface GameInterface {
    void addVirtualView(VirtualView virtualView);

    void addPlayer(String nickname, Totem totem) throws JoinGameException;

    void managePlaceTotem(String nickname, char tileId) throws PlaceTotemException, PlayerNotFoundException;

    void managePickCard(String nickname, int cardId, boolean isUpperRow) throws PickCardException, PlayerNotFoundException;

    boolean isLobbyFull();

    boolean isNicknameTaken(String nickname);

    String getCurrentPlayerByNickname();

    int getId();

    GameEventInterface buildRowsUpdatedEvent();
}
