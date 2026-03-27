package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Player;

public interface OfferTileInterface {
    char getLetter();

    boolean isHam();

    int getNumUpArrows();

    int getNumDownArrows();

    int getMinPlayers();

    boolean isBusy();

    Player getPlayer();

    void setPlayer(Player player);

    void clearOfferTile();

    void registerPick(boolean upperRow);

    boolean isDone();

    void initPicks();

    void clearRemainingPicks(boolean upperRow);
}
