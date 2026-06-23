package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;


/**
 * Defines the operations available on the turn order tile.
 */
public interface TurnOrderTileInterface {

    /**
     * Returns the players ordered by their assigned turn order slot.
     *
     * @return the players in turn order
     */
    ArrayList<PlayerInterface> getOrder();


    /**
     * Returns the slot assigned to the specified player.
     *
     * @param playerInterface the player to search for
     * @return the slot occupied by the player
     * @throws GameException if the player does not occupy any slot
     */
    TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface) throws GameException;


    /**
     * Indicates whether all turn order slots are free.
     *
     * @return {@code true} if no slot is occupied
     */
    boolean areAllSlotsFree();


    /**
     * Returns all slots of the turn order tile.
     *
     * @return the turn order slots
     */
    List<TurnOrderSlotInterface> getSlots();


    /**
     * Assigns a player to the first available slot.
     *
     * @param p the player to assign
     * @return the slot assigned to the player
     * @throws GameException if no slot is available
     */
    TurnOrderSlotInterface setInFirstFreeSlot(PlayerInterface p) throws GameException;

    /**
     * Creates a copy of this turn order tile.
     *
     * @return a copy of this tile
     */
    TurnOrderTileInterface copy();
}
