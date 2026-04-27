package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.sql.Array;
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
        return new ClientTurnOrderTile(numPlayers, slots);
    }
}
