package it.polimi.ingsw.is26am41.Board;
import it.polimi.ingsw.is26am41.Player.Player;

public class OfferTile {
    private final char letter;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private final int minPlayers;
    private boolean busy;
    private Player player;

    public OfferTile(char letter, boolean ham, int numUpArrows, int numDownArrows, int minPlayers) {
        this.letter = letter;
        this.ham = ham;
        this.numUpArrows = numUpArrows;
        this.numDownArrows = numDownArrows;
        this.minPlayers = minPlayers;
        this.busy = false;
        this.player = null;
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

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
        this.busy = true;
    }

    public void clearOfferTile() {
        this.player = null;
        this.busy = false;
    }

    public void registerPick(boolean upperRow) {
        //decrementa upremaining o downremaining
    }

    public boolean isDone() {
        //true se sono finiti i pick
        return true;
    }
}
