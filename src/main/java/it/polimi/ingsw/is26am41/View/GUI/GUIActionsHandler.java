package it.polimi.ingsw.is26am41.View.GUI;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

public interface GUIActionsHandler {
    void handleCreateGame(String nickname, int numPlayers, Totem totem);
    void handleJoinGame(String nickname, int gameId, Totem totem);
    void handlePlaceTotem(char tileId);

    void setMyNickname(String nickname);
    void setJoiningGameTotalPlayers(int totalPlayers);

    void handlePickCard(int cardId);
    void handleShowGames();
    void handleRefreshGames();

    void handleSkipTurn();
    void handleSkipExtraPick();

    void handleQuit();

    void handleGetLeaderboard(int numPlayers);
}
