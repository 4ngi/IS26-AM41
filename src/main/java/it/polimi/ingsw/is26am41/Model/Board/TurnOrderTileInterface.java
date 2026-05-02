package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

public interface TurnOrderTileInterface {
    ArrayList<PlayerInterface> getOrder();

    TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface) throws GameException;

    boolean areAllSlotsFree();

    List<TurnOrderSlotInterface> getSlots();

    TurnOrderSlotInterface setInFirstFreeSlot(PlayerInterface p) throws GameException;

    TurnOrderTileInterface copy();
}
