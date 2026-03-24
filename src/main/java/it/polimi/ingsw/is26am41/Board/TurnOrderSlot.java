package it.polimi.ingsw.is26am41.Board;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;

public class TurnOrderSlot {
    private boolean busy;
    private Player player;
    private final int ham;
    private final int pp;

    public TurnOrderSlot(int ham, int pp) {
        this.ham = ham;
        this.pp = pp;
        this.busy = false;
        this.player = null;
    }

    public boolean isBusy(){
        return busy;
    }

    /**
    public boolean isLastSlot() {
        return ham == -1;
    }
    */

    public Player getPlayer() {
        return player;
    }

    public int getHam() {
        return ham;
    }

    public int getPP() {
        return pp;
    }

    public void setPlayer(Player player) {
        this.player = player;
        this.busy = true;
    }

    public void clearOrderSlot() {
        this.player = null;
        this.busy = false;
    }
}
