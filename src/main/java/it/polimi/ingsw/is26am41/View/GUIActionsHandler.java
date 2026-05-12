package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

public interface GUIActionsHandler {
    void handleNewGame(String nickname, int numPlayers, Totem totem);
    void handleJoinGame(String nickname, int gameId, Totem totem);
}
