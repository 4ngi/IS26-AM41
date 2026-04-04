package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.ArrayList;

/**
 * Estende TurnOrderTile sovrascrivendo getSlotByPlayer().
 * Lo slot restituito è configurabile dal test.
 */
public class FakeTurnOrderTile extends TurnOrderTile {

    private TurnOrderSlotInterface slotToReturn;

    public FakeTurnOrderTile() {
        super(new ArrayList<>()); // chiama il costruttore di TurnOrderTile
    }

    public void setSlotToReturn(TurnOrderSlotInterface slot) {
        this.slotToReturn = slot;
    }

    @Override
    public TurnOrderSlotInterface getSlotByPlayer(PlayerInterface player) {
        return slotToReturn;
    }
}