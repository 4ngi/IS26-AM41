package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Defines the operations available on a turn order slot.
 */
public interface TurnOrderSlotInterface {
    /**
     * Indicates whether the slot is currently occupied by a player.
     *
     * @return {@code true} if a player occupies the slot
     */
    boolean isBusy();

    /**
     * Returns the player assigned to this slot.
     *
     * @return the assigned player, or {@code null} if the slot is free
     */
    PlayerInterface getPlayer();

    /**
     * Returns the ham bonus associated with this slot.
     *
     * @return the ham bonus
     */
    int getHam();

    /**
     * Returns the prestige points associated with this slot.
     *
     * @return the prestige points bonus
     */
    int getPP();

    /**
     * Assigns a player to this slot.
     *
     * @param playerInterface the player to assign
     */
    void setPlayer(PlayerInterface playerInterface);

    /**
     * Clears the player assignment from this slot.
     */
    void clearOrderSlot();

    /**
     * Returns the position of this slot in the turn order.
     *
     * @return the turn order position
     */
    int getPosition();

    /**
     * Creates a copy of this turn order slot.
     *
     * @return a copy of this slot
     */
    TurnOrderSlotInterface copy();
}
