package it.polimi.ingsw.is26am41.Network.Client.CModel;

public class ClientOfferTile {
    private final char id;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private int upRemainingPicks;
    private int downRemainingPicks;
    private boolean busy;
    private ClientPlayer player;


    /**
     * Creates an offer tile with its static row-pick configuration.
     *
     * @param id identifier of the offer tile
     * @param ham whether the tile provides ham
     * @param numUpArrows number of picks available in the upper row
     * @param numDownArrows number of picks available in the lower row
     */
    public ClientOfferTile(char id, boolean ham, int numUpArrows, int numDownArrows) {
        this.id             = id;
        this.ham            = ham;
        this.numUpArrows    = numUpArrows;
        this.numDownArrows  = numDownArrows;
        this.busy           = false;
    }

    /**
     * Returns the identifier of this offer tile.
     *
     * @return offer tile identifier
     */
    public char getId() {return id;}

    /**
     * Returns the player currently occupying this tile.
     *
     * @return occupying player, or {@code null} if the tile is free
     */
    public ClientPlayer  getPlayer() {return player;}

    /**
     * Indicates whether this tile provides ham.
     *
     * @return {@code true} if the tile provides ham
     */
    public boolean isHam()             { return ham; }

    /**
     * Returns the number of picks available in the upper row.
     *
     * @return upper-row pick count
     */
    public int getNumUpArrows()        { return numUpArrows; }

    /**
     * Returns the number of picks available in the lower row.
     *
     * @return lower-row pick count
     */
    public int getNumDownArrows()      { return numDownArrows; }

    /**
     * Indicates whether this tile is occupied by a player.
     *
     * @return {@code true} if the tile is occupied
     */
    public boolean isBusy()            { return busy; }

    /**
     * Returns the remaining picks for the selected card row.
     *
     * @param upperRow {@code true} for the upper row, {@code false} for the lower row
     * @return remaining picks in the selected row
     */
    public int getRemainingPicks(boolean upperRow) {
        if (upperRow) {return upRemainingPicks;}
        else {return downRemainingPicks;}
    }

    /**
     * Assigns a player to this tile and restores its available picks.
     *
     * @param player player occupying the tile
     */
    public void setPlayer(ClientPlayer player) {
        this.player = player;
        this.busy = true;
        this.upRemainingPicks   = this.numUpArrows;
        this.downRemainingPicks = this.numDownArrows;
    }

    /**
     * Updates the remaining picks for one card row.
     *
     * @param upper {@code true} for the upper row, {@code false} for the lower row
     * @param remainingPicks new number of remaining picks
     */
    public void setRemainingPicks(boolean upper, int remainingPicks) {
        if (upper) upRemainingPicks   = remainingPicks;
        else          downRemainingPicks = remainingPicks;
    }

    /**
     * Removes the player currently assigned to this tile.
     */
    public void clearOfferTile() {
        this.player = null;
        this.busy = false;
    }

    /**
     * Creates a new unoccupied tile with the same static configuration.
     *
     * @return copy of this offer tile
     */
    public ClientOfferTile copy() {
        return new ClientOfferTile(id, ham, numUpArrows, numDownArrows);
    }
}
