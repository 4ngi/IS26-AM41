package it.polimi.ingsw.is26am41.Board;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class OfferTile implements OfferTileInterface {
    private final char letter;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private final int minPlayers;
    private boolean busy;
    private PlayerInterface player;

    public OfferTile(char letter, boolean ham, int numUpArrows, int numDownArrows, int minPlayers) {
        this.letter = letter;
        this.ham = ham;
        this.numUpArrows = numUpArrows;
        this.numDownArrows = numDownArrows;
        this.minPlayers = minPlayers;
        this.busy = false;
        this.player = null;
    }

    @Override
    public char getLetter() {
        return letter;
    }

    @Override
    public boolean isHam() {
        return ham;
    }

    @Override
    public int getNumUpArrows() {
        return numUpArrows;
    }

    @Override
    public int getNumDownArrows() {
        return numDownArrows;
    }

    @Override
    public int getMinPlayers(){
        return minPlayers;
    }

    @Override
    public boolean isBusy() {
        return busy;
    }

    @Override
    public PlayerInterface getPlayer() {
        return player;
    }

    @Override
    public void setPlayer(PlayerInterface player) {
        this.player = player;
        this.busy = true;
    }

    @Override
    public void clearOfferTile() {
        this.player = null;
        this.busy = false;
    }

    @Override
    public void registerPick(boolean upperRow) {
        //decrementa upremaining o downremaining
    }

    @Override
    public boolean isDone() {
        //true se sono finiti i pick
        return true;
    }
}
