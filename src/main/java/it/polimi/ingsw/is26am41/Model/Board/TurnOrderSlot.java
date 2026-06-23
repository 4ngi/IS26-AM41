
package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Represents a position in the turn order tile.
 */
public class TurnOrderSlot implements TurnOrderSlotInterface {
    private boolean busy;
    private PlayerInterface playerInterface;
    private int position;
    private final int ham;
    private final int pp;


    /**
     * Creates an empty turn order slot with its associated bonuses.
     *
     * @param position the position in the turn order
     * @param ham the ham bonus associated with the slot
     * @param pp the prestige points associated with the slot
     */
    public TurnOrderSlot(int position, int ham, int pp) {
        this.position = position;
        this.ham = ham;
        this.pp = pp;
        this.busy = false;
        this.playerInterface = null;
    }

    /**
     * Indicates whether the slot is occupied by a player.
     *
     * @return {@code true} if a player occupies the slot
     */
    @Override
    public boolean isBusy(){
        return busy;
    }

    /**
     * Returns the player assigned to this slot.
     *
     * @return the assigned player, or {@code null} if the slot is free
     */
    @Override
    public PlayerInterface getPlayer() {
        return playerInterface;
    }

    /**
     * Returns the ham bonus associated with this slot.
     *
     * @return the ham bonus
     */
    @Override
    public int getHam() {
        return ham;
    }

    /**
     * Returns the prestige points associated with this slot.
     *
     * @return the prestige points bonus
     */
    @Override
    public int getPP() {
        return pp;
    }

    /**
     * Assigns a player to this slot.
     *
     * @param playerInterface the player to assign
     */
    @Override
    public void setPlayer(PlayerInterface playerInterface) {
        this.playerInterface = playerInterface;
        this.busy = true;
    }

    /**
     * Clears the player assignment from this slot.
     */
    @Override
    public void clearOrderSlot() {
        this.playerInterface = null;
        this.busy = false;
    }

    /**
     * Returns the position of this slot in the turn order.
     *
     * @return the turn order position
     */
    @Override
    public int getPosition() {
        return position;
    }

    /**
     * Creates an empty copy of this turn order slot.
     *
     * @return a copy of this slot
     */
    @Override
    public TurnOrderSlotInterface copy() {
        return new TurnOrderSlot(position, ham, pp);
    }
}
