package it.polimi.ingsw.is26am41.Network.Client.CModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClientTurnOrderTile {
    private final int numPlayers;
    private final List<ClientTurnOrderSlot> slots;

    /**
     * Creates a turn order tile for the specified number of players.
     *
     * @param numPlayers number of players supported by the tile
     * @param slots ordered slots contained in the tile
     */
    public ClientTurnOrderTile(int numPlayers, List<ClientTurnOrderSlot> slots) {
        this.numPlayers = numPlayers;
        this.slots = slots;
    }

    /**
     * Returns the slot at the specified position.
     *
     * @param pos position of the requested slot
     * @return corresponding turn order slot
     */
    public ClientTurnOrderSlot getSlot(int pos) {
        return slots.get(pos);
    }

    /**
     * Returns an unmodifiable view of the turn order slots.
     *
     * @return ordered turn order slots
     */
    public List<ClientTurnOrderSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    /**
     * Assigns the specified player to the first available turn order slot.
     *
     * @param p player to assign
     */
    public void setInFirstFreeSlot(ClientPlayer p) {
        for (ClientTurnOrderSlot slot : slots) {
            if (!slot.isBusy()) {
                slot.setPlayer(p);
                return;
            }
        }
    }

    /**
     * Creates a copy of this tile with equivalent unoccupied slots.
     *
     * @return copied turn order tile
     */
    public ClientTurnOrderTile copy() {
        List<ClientTurnOrderSlot> slotsCopy = new ArrayList<>();
        for (ClientTurnOrderSlot slot : slots) {
            slotsCopy.add(new ClientTurnOrderSlot(slot.getPosition(), slot.getFood(), slot.getPP()));
        }
        return new ClientTurnOrderTile(numPlayers, slotsCopy);
    }}
