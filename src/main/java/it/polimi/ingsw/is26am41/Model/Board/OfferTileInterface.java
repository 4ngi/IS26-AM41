package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface OfferTileInterface {
    char getId();

    boolean isHam();

    int getNumUpArrows();

    int getNumDownArrows();

    int getMinPlayers();

    boolean isBusy();

    PlayerInterface getPlayer();

    void setPlayer(PlayerInterface player);

    void clearOfferTile();

    void registerPick(boolean upperRow);

    boolean isDone();

    void initPicks();

    void clearRemainingPicks(boolean upperRow);

    int getRemainingPicks(boolean upperRow);

    OfferTileInterface copy();
}
