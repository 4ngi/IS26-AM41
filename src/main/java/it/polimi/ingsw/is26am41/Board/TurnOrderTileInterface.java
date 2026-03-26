package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

public interface TurnOrderTileInterface {
    ArrayList<PlayerInterface> getOrder();

    TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface);

    TurnOrderSlotInterface getFirstFreeSlot();

    boolean areAllSlotsFree();

    List<TurnOrderSlotInterface> getSlots();

    void setInFirstFreeSlot(PlayerInterface p);
}
