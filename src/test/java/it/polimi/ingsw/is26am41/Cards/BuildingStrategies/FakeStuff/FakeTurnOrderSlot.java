package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Player.Totem;

/**
 * falso di TurnOrderSlotInterface.
 */
public class FakeTurnOrderSlot implements TurnOrderSlotInterface {

    private int ham;
    private Totem totem;

    public FakeTurnOrderSlot(int ham) { this.ham = ham; }

    public void setHam(int ham) { this.ham = ham; }

    // settati randomici
    @Override
    public boolean isBusy() {
        return false;
    }

    @Override
    public PlayerInterface getPlayer() {
        return null;
    }

    @Override public int   getHam()              { return ham; }

    @Override
    public int getPP() {
        return 0;
    }

    @Override
    public void setPlayer(PlayerInterface playerInterface) {

    }

    @Override
    public void clearOrderSlot() {

    }
}

