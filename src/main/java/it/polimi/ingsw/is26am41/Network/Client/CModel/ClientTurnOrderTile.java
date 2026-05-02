package it.polimi.ingsw.is26am41.Network.Client.CModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClientTurnOrderTile {
    private final int numPlayers;
    private final List<ClientTurnOrderSlot> slots;

    public ClientTurnOrderTile(int numPlayers, List<ClientTurnOrderSlot> slots) {
        this.numPlayers = numPlayers;
        this.slots = slots;
    }

    public ClientTurnOrderSlot getSlot(int pos) {
        return slots.get(pos);
    }

    public List<ClientTurnOrderSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    public void setInFirstFreeSlot(ClientPlayer p) {
        for (ClientTurnOrderSlot slot : slots) {
            if (!slot.isBusy()) {
                slot.setPlayer(p);
                return;
            }
        }
    }

    public ClientTurnOrderTile copy() {
        List<ClientTurnOrderSlot> slotsCopy = new ArrayList<>();
        for (ClientTurnOrderSlot slot : slots) {
            slotsCopy.add(new ClientTurnOrderSlot(slot.getPosition(), slot.getFood(), slot.getPP()));
        }
        return new ClientTurnOrderTile(numPlayers, slotsCopy);
    }}
