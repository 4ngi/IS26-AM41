package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import java.util.ArrayList;
import java.util.List;

public class TurnOrderTile {

    private final List<TurnOrderSlot> slots;

    public TurnOrderTile(List<TurnOrderSlot> slots) {
        this.slots = slots;
    }

    public ArrayList<Totem> getOrder() {
        ArrayList<Totem> order = new ArrayList<>();
        for (TurnOrderSlot slot : slots) {
            if (slot.isBusy()) {
                order.add(slot.getTotem());
            }
        }
        return order;
    }

    public TurnOrderSlot getSlotByTotem(Totem totem) {
        for (TurnOrderSlot slot : slots) {
            if (slot.isBusy() && totem.equals(slot.getTotem())) {
                return slot;
            }
        }
        throw new IllegalStateException("No slot found for totem: " + totem);
    }

    public TurnOrderSlot getFirstFreeSlot() {
        for (TurnOrderSlot slot : slots) {
            if (!slot.isBusy()) {
                return slot;
            }
        }
        throw new IllegalStateException("No free slot available in TurnOrderTile");
    }

    public boolean areAllSlotsFree() {
        for (TurnOrderSlot slot : slots) {
            if (slot.isBusy()) return false;
        }
        return true;
    }

    public List<TurnOrderSlot> getSlots() {
        return slots;
    }
}
