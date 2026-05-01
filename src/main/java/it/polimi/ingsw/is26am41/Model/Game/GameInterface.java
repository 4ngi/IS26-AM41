package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

public interface GameInterface {

    void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws JoinGameException;

    void managePlaceTotem(String nickname, char tileId) throws PlaceTotemException, PlayerNotFoundException;

    void managePickCard(String nickname, int cardId) throws PickCardException, PlayerNotFoundException;

    void manageSkipExtraPick() throws GameException;

    boolean isLobbyFull();

    boolean isNicknameTaken(String nickname);

    String getCurrentPlayerByNickname();

    int getId();
}
