package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;

import java.util.List;

public class ClientTurnOrderTile {
    private final int numPlayers;
    private final List<ClientTurnOrderSlot> slots;

    public ClientTurnOrderTile(int numPlayers, List<ClientTurnOrderSlot> slots) {
        this.numPlayers = numPlayers;
        this.slots = slots;
    }
}
