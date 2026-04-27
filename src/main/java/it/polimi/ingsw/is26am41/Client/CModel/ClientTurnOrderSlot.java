package it.polimi.ingsw.is26am41.Client.CModel;

public class ClientTurnOrderSlot {
    private boolean busy;
    private ClientPlayer player;
    private final int ham;
    private final int pp;

    //constructor
    public ClientTurnOrderSlot( ) {
        this.ham = 0;
        this.pp = 0;
        this.busy = false;
        this.player = null;
    }

    public ClientPlayer  getPlayer() {return player;}
    public boolean isBusy()           { return busy; }
    public int getHam()               { return ham; }
    public int getPP()                { return pp; }
    public void setPlayer(ClientPlayer player) {
        this.player = player;
        this.busy = true;
    }
    public void clearOrderSlot() {
        this.player = null;
        this.busy = false;
    }
}
