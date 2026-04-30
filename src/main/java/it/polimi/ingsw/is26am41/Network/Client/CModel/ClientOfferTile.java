package it.polimi.ingsw.is26am41.Network.Client.CModel;

public class ClientOfferTile {
    private final char id;
    private final boolean ham;
    private final int numUpArrows;
    private final int numDownArrows;
    private int upRemainingPicks;
    private int downRemainingPicks;
    private boolean busy;
    private ClientPlayer player;


    //constructor
    public ClientOfferTile(char id, boolean ham, int numUpArrows, int numDownArrows) {
        this.id             = id;
        this.ham            = ham;
        this.numUpArrows    = numUpArrows;
        this.numDownArrows  = numDownArrows;
        this.busy           = false;
    }

    public char getId() {return id;}
    public ClientPlayer  getPlayer() {return player;}
    public boolean isHam()             { return ham; }
    public int getNumUpArrows()        { return numUpArrows; }
    public int getNumDownArrows()      { return numDownArrows; }
    public boolean isBusy()            { return busy; }
    public int getRemainingPicks(boolean upperRow) {
        if (upperRow) {return upRemainingPicks;}
        else {return downRemainingPicks;}
    }
    public void setPlayer(ClientPlayer player) {
        this.player = player;
        this.busy = true;
        this.upRemainingPicks   = this.numUpArrows;
        this.downRemainingPicks = this.numDownArrows;
    }
    public void setRemainingPicks(boolean upper, int remainingPicks) {
        if (upper) upRemainingPicks   = remainingPicks;
        else          downRemainingPicks = remainingPicks;
    }
    public void clearOfferTile() {
        this.player = null;
        this.busy = false;
    }

    public ClientOfferTile copy() {
        return new ClientOfferTile(id, ham, numUpArrows, numDownArrows);
    }
}
