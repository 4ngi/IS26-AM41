package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class TurnOrderSlot implements TurnOrderSlotInterface {
    private boolean busy;
    private PlayerInterface playerInterface;
    private final int ham;
    private final int pp;

    public TurnOrderSlot(int ham, int pp) {
        this.ham = ham;
        this.pp = pp;
        this.busy = false;
        this.playerInterface = null;
    }

    @Override
    public boolean isBusy(){
        return busy;
    }

    @Override
    public PlayerInterface getPlayer() {
        return playerInterface;
    }

    @Override
    public int getHam() {
        return ham;
    }

    @Override
    public int getPP() {
        return pp;
    }

    @Override
    public void setPlayer(PlayerInterface playerInterface) {
        this.playerInterface = playerInterface;
        this.busy = true;
    }

    @Override
    public void clearOrderSlot() {
        this.playerInterface = null;
        this.busy = false;
    }
}
