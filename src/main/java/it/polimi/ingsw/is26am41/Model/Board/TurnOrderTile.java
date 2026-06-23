package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the turn order tile and its available player slots.
 */
public class TurnOrderTile implements TurnOrderTileInterface {

    private final List<TurnOrderSlotInterface> slots;

    /**
     * Creates a turn order tile with the provided slots.
     *
     * @param slots the slots composing the turn order tile
     */
    public TurnOrderTile(List<TurnOrderSlotInterface> slots) {
        this.slots = slots;
    }

    /**
     * Returns the players occupying slots in turn order.
     *
     * @return the players currently assigned to turn order slots
     */
    @Override
    public ArrayList<PlayerInterface> getOrder() {
        ArrayList<PlayerInterface> order = new ArrayList<>();
        for (TurnOrderSlotInterface slot : slots) {
            if (slot.isBusy()) {
                order.add(slot.getPlayer());
            }
        }
        return order;
    }

    /**
     * Returns the slot occupied by the specified player.
     *
     * @param playerInterface the player to search for
     * @return the slot assigned to the player
     * @throws GameException if the player does not occupy any slot
     */
    @Override
    public TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface) throws GameException {
        for (TurnOrderSlotInterface slot : slots) {
            if (slot.isBusy() && playerInterface.equals(slot.getPlayer())) {
                return slot;
            }
        }
        throw new GameException("No slot found for Player: " + playerInterface);
    }

    /**
     * Indicates whether every slot is free.
     *
     * @return {@code true} if no slot is occupied
     */
    @Override
    public boolean areAllSlotsFree() {
        for (TurnOrderSlotInterface slot : slots) {
            if (slot.isBusy()) return false;
        }
        return true;
    }

    /**
     * Returns the slots of this turn order tile.
     *
     * @return the turn order slots
     */
    @Override
    public List<TurnOrderSlotInterface> getSlots() {
        return slots;
    }

    /**
     * Assigns a player to the first available slot.
     *
     * @param p the player to assign
     * @return the slot assigned to the player
     * @throws GameException if no free slot is available
     */
    @Override
    public TurnOrderSlotInterface setInFirstFreeSlot(PlayerInterface p) throws GameException {
        for (TurnOrderSlotInterface slot : slots) {
            if (!slot.isBusy()) {
                slot.setPlayer(p);
                return slot;
            }
        }
        throw new GameException("No free slot available in TurnOrderTile");
    }

    /**
     * Creates a new turn order tile with copies of all slots.
     *
     * @return an empty copy of this turn order tile
     */
    @Override
    public TurnOrderTileInterface copy() {
        List<TurnOrderSlotInterface> slotsCopy = new ArrayList<>();
        for (TurnOrderSlotInterface slot : slots) {
            slotsCopy.add(slot.copy()); // vedi sotto
        }
        return new TurnOrderTile(slotsCopy);
    }

}
