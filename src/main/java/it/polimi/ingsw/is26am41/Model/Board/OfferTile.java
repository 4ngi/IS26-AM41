package it.polimi.ingsw.is26am41.Model.Board;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Represents an offer tile that can be occupied by a player during a turn.
 */
public class OfferTile implements OfferTileInterface {
    private final char id;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private int upremainingpicks;
    private int downremainingpicks;
    private final int minPlayers;
    private boolean busy;
    private PlayerInterface player;

    /**
     * Creates an offer tile with its board configuration.
     *
     * @param id the tile identifier
     * @param ham whether the tile provides the ham bonus
     * @param numUpArrows the number of picks available from the upper row
     * @param numDownArrows the number of picks available from the lower row
     * @param minPlayers the minimum number of players required for the tile
     */
    public OfferTile(char id, boolean ham, int numUpArrows, int numDownArrows, int minPlayers) {
        this.id = id;
        this.ham = ham;
        this.numUpArrows = numUpArrows;
        this.numDownArrows = numDownArrows;
        this.upremainingpicks = numUpArrows;
        this.downremainingpicks = numDownArrows;
        this.minPlayers = minPlayers;
        this.busy = false;
        this.player = null;
    }

    /**
     * Returns the identifier of this tile.
     *
     * @return the tile identifier
     */
    @Override
    public char getId() {
        return id;
    }

    /**
     * Indicates whether this tile provides the ham bonus.
     *
     * @return {@code true} if this is a ham tile
     */
    @Override
    public boolean isHam() {
        return ham;
    }

    /**
     * Returns the number of upper-row picks configured for this tile.
     *
     * @return the number of upper-row picks
     */
    @Override
    public int getNumUpArrows() {
        return numUpArrows;
    }

    /**
     * Returns the number of lower-row picks configured for this tile.
     *
     * @return the number of lower-row picks
     */
    @Override
    public int getNumDownArrows() {
        return numDownArrows;
    }

    /**
     * Returns the minimum number of players required for this tile.
     *
     * @return the minimum supported player count
     */
    @Override
    public int getMinPlayers() {
        return minPlayers;
    }

    /**
     * Indicates whether the tile is occupied.
     *
     * @return {@code true} if a player is assigned to the tile
     */
    @Override
    public boolean isBusy() {
        return busy;
    }

    /**
     * Returns the player assigned to this tile.
     *
     * @return the assigned player, or {@code null} if the tile is free
     */
    @Override
    public PlayerInterface getPlayer() {
        return player;
    }

    /**
     * Assigns a player to this tile.
     *
     * @param player the player to assign
     */
    @Override
    public void setPlayer(PlayerInterface player) {
        this.player = player;
        this.busy = true;
    }

    /**
     * Clears the assigned player and marks the tile as free.
     */
    @Override
    public void clearOfferTile() {
        this.player = null;
        this.busy = false;
    }

    /**
     * Restores the remaining picks to the values configured for this tile.
     */
    @Override
    public void initPicks(){
        upremainingpicks = numUpArrows;
        downremainingpicks = numDownArrows;
    }

    /**
     * Registers one pick from the specified row.
     *
     * @param upperRow whether the pick was made from the upper row
     */
    @Override
    public void registerPick(boolean upperRow) {
        if (upperRow) {
            upremainingpicks-- ;      //decrementa upremainingpicks o downremaining
        }else {
            downremainingpicks --;
        }
    }
    /**
     * Removes all remaining picks for the specified row.
     *
     * @param upperRow whether to clear the upper-row picks
     */
    @Override
    public void clearRemainingPicks(boolean upperRow){
        if (upperRow) {
            upremainingpicks = 0;     //azzera i pick della row vuota
        }else {
            downremainingpicks = 0;
        }
    }

    /**
     * Indicates whether no picks remain on either row.
     *
     * @return {@code true} if all picks have been used or cleared
     */
    @Override
    public boolean isDone() {
        return (upremainingpicks == 0 && downremainingpicks == 0); //true se sono finiti i pick
    }

    /**
     * Returns the remaining picks for the specified row.
     *
     * @param upperRow whether to inspect the upper row
     * @return the number of remaining picks
     */
    @Override
    public int getRemainingPicks(boolean upperRow) {
        if (upperRow) {return upremainingpicks;}
        else {return downremainingpicks;}
    }

    /**
     * Creates a new tile with the same static configuration.
     *
     * @return a copy of this tile
     */
    @Override
    public OfferTileInterface copy() {
        return new OfferTile(id, ham, numUpArrows, numDownArrows, minPlayers);
    }
}