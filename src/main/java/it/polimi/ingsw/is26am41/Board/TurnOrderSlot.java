package it.polimi.ingsw.is26am41.Board;
import it.polimi.ingsw.is26am41.Player.Totem;

public class TurnOrderSlot {
    private boolean busy;
    private Totem totem;
    private final int ham;
    private final int pp;

    public TurnOrderSlot(int ham, int pp) {
        this.ham = ham;
        this.pp = pp;
        this.busy = false;
        this.totem = null;
    }

    public boolean isBusy(){
        return busy;
    }

    /**
    public boolean isLastSlot() {
        return ham == -1;
    }
    */

    public Totem getTotem() {
        return totem;
    }

    public int getHam() {
        return ham;
    }

    public int getPP() {
        return pp;
    }

    public void setTotem(Totem totem) {
        this.totem = totem;
        this.busy = true;
    }

    public void clearOrderSlot() {
        this.totem = null;
        this.busy = false;
    }
}
