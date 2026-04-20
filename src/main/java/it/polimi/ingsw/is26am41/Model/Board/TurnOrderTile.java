package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

public class TurnOrderTile implements TurnOrderTileInterface {

    private final List<TurnOrderSlotInterface> slots;

    public TurnOrderTile(List<TurnOrderSlotInterface> slots) {
        this.slots = slots;
    }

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

    @Override
    public TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface) {
        for (TurnOrderSlotInterface slot : slots) {
            if (slot.isBusy() && playerInterface.equals(slot.getPlayer())) {
                return slot;
            }
        }
        throw new IllegalArgumentException("No slot found for Player: " + playerInterface);
    }

    @Override
    public boolean areAllSlotsFree() {
        for (TurnOrderSlotInterface slot : slots) {
            if (slot.isBusy()) return false;
        }
        return true;
    }

    @Override
    public List<TurnOrderSlotInterface> getSlots() {
        return slots;
    }

    @Override
    public TurnOrderSlotInterface setInFirstFreeSlot(PlayerInterface p) {
        for (TurnOrderSlotInterface slot : slots) {
            if (!slot.isBusy()) {
                slot.setPlayer(p);
                return slot;
            }
        }
        throw new IllegalStateException("No free slot available in TurnOrderTile");
    }

}
