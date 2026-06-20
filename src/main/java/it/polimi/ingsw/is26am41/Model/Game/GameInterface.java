package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.util.List;

public interface GameInterface {

    void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException;

    void managePlaceTotem(String nickname, char tileId) throws GameException;

    void managePickCard(String nickname, int cardId) throws GameException;

    void manageSkipExtraPick() throws GameException;

    void manageSkipTurn() throws GameException;

    boolean isLobbyFull();

    boolean isNicknameTaken(String nickname);
    boolean isTotemTaken(Totem totem);

    String getCurrentPlayerByNickname();

    int getId();
    int getNumPlayers();
    int getCurrentPlayersNumber();
    List<Totem> getAvailableTotems();

    void end(String nickname) throws GameException;

    void removeView(VirtualView view);
}
