package it.polimi.ingsw.is26am41.Model.Board;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class OfferTile implements OfferTileInterface {
    private final char id;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private int upremainingpicks;
    private int downremainingpicks;
    private final int minPlayers;
    private boolean busy;
    private PlayerInterface player;

    public OfferTile(char id, boolean ham, int numUpArrows, int numDownArrows, int minPlayers) {
        this.id = id;
        this.ham = ham;
        this.numUpArrows = numUpArrows;
        this.numDownArrows = numDownArrows;
        this.upremainingpicks = numUpArrows;
        this.downremainingpicks = numDownArrows;
        this.minPlayers = minPlayers;
        this.busy = false;
        this.player = null;
    }

    @Override
    public char getId() {
        return id;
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
    public int getMinPlayers() {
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
    public void initPicks(){
        upremainingpicks = numUpArrows;
        downremainingpicks = numDownArrows;
    }

    @Override
    public void registerPick(boolean upperRow) {
        if (upperRow) {
            upremainingpicks-- ;      //decrementa upremainingpicks o downremaining
        }else {
            downremainingpicks --;
        }
    }

    @Override
    public void clearRemainingPicks(boolean upperRow){
        if (upperRow) {
            upremainingpicks = 0;     //azzera i pick della row vuota
        }else {
            downremainingpicks = 0;
        }
    }

    @Override
    public boolean isDone() {
        return (upremainingpicks == 0 && downremainingpicks == 0); //true se sono finiti i pick
    }

    @Override
    public int getRemainingPicks(boolean upperRow) {
        if (upperRow) {return upremainingpicks;}
        else {return downremainingpicks;}
    }

    @Override
    public OfferTileInterface copy() {
        return new OfferTile(id, ham, numUpArrows, numDownArrows, minPlayers);
    }
}