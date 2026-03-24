package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Player;
import java.util.ArrayList;
import java.util.List;

public class TurnOrderTile {

    private final List<TurnOrderSlot> slots;

    public TurnOrderTile(List<TurnOrderSlot> slots) {
        this.slots = slots;
    }

    public ArrayList<Player> getOrder() {
        ArrayList<Player> order = new ArrayList<>();
        for (TurnOrderSlot slot : slots) {
            if (slot.isBusy()) {
                order.add(slot.getPlayer());
            }
        }
        return order;
    }

    public TurnOrderSlot getSlotByPlayer(Player player) {
        for (TurnOrderSlot slot : slots) {
            if (slot.isBusy() && player.equals(slot.getPlayer())) {
                return slot;
            }
        }
        throw new IllegalStateException("No slot found for Player: " + player);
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

    public void setInFirstFreeSlot(Player p) {

    }
}
