package it.polimi.ingsw.is26am41.Board;
import it.polimi.ingsw.is26am41.Player.Totem;

public class OfferTile {
    private final char letter;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private final int minPlayers;
    private boolean busy;
    private Totem totem;

    public OfferTile(char letter, boolean ham, int numUpArrows, int numDownArrows, int minPlayers) {
        this.letter = letter;
        this.ham = ham;
        this.numUpArrows = numUpArrows;
        this.numDownArrows = numDownArrows;
        this.minPlayers = minPlayers;
        this.busy = false;
        this.totem = null;
    }

    public char getLetter() {
        return letter;
    }

    public boolean isHam() {
        return ham;
    }

    public int getNumUpArrows() {
        return numUpArrows;
    }

    public int getNumDownArrows() {
        return numDownArrows;
    }

    public int getMinPlayers(){
        return minPlayers;
    }

    public boolean isBusy() {
        return busy;
    }

    public Totem getTotem() {
        return totem;
    }

    public void setTotem(Totem totem) {
        this.totem = totem;
        this.busy = true;
    }

    public void clearOfferTile() {
        this.totem = null;
        this.busy = false;
    }
}
