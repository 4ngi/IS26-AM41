package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Defines the operations available on an offer tile of the game board.
 */
public interface OfferTileInterface {
    /**
     * Returns the identifier of this offer tile.
     *
     * @return the tile identifier
     */
    char getId();

    /**
     * Indicates whether this tile provides the ham bonus.
     *
     * @return {@code true} if this is a ham tile
     */
    boolean isHam();

    /**
     * Returns the number of upward arrows on this tile.
     *
     * @return the number of upward arrows
     */
    int getNumUpArrows();

    /**
     * Returns the number of downward arrows on this tile.
     *
     * @return the number of downward arrows
     */
    int getNumDownArrows();

    /**
     * Returns the minimum number of players required for this tile.
     *
     * @return the minimum supported player count
     */
    int getMinPlayers();

    /**
     * Indicates whether the tile is currently occupied by a player.
     *
     * @return {@code true} if the tile is occupied
     */
    boolean isBusy();

    /**
     * Returns the player currently assigned to this tile.
     *
     * @return the assigned player, or {@code null} if the tile is free
     */
    PlayerInterface getPlayer();

    /**
     * Assigns a player to this tile.
     *
     * @param player the player to assign
     */
    void setPlayer(PlayerInterface player);

    /**
     * Clears the player assignment and resets the tile state.
     */
    void clearOfferTile();

    /**
     * Registers a card pick from the specified row.
     *
     * @param upperRow whether the pick was made from the upper row
     */
    void registerPick(boolean upperRow);

    /**
     * Indicates whether all picks available on this tile have been completed.
     *
     * @return {@code true} if no picks remain
     */
    boolean isDone();

    /**
     * Initializes the remaining picks for this tile.
     */
    void initPicks();

    /**
     * Clears the remaining picks for the specified row.
     *
     * @param upperRow whether to clear picks for the upper row
     */
    void clearRemainingPicks(boolean upperRow);

    /**
     * Returns the remaining picks available for the specified row.
     *
     * @param upperRow whether to inspect the upper row
     * @return the number of remaining picks
     */
    int getRemainingPicks(boolean upperRow);

    /**
     * Creates a copy of this offer tile.
     *
     * @return a copy of this tile
     */
    OfferTileInterface copy();
}
