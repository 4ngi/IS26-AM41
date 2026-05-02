package it.polimi.ingsw.is26am41.Network.Client.CModel;

public class ClientTurnOrderSlot {
    private int position;
    private boolean busy;
    private ClientPlayer player;
    private final int food;
    private final int pp;

    //constructor
    public ClientTurnOrderSlot(int position, int food, int pp ) {
        this.position = position;
        this.food = food;
        this.pp = pp;
        this.busy = false;
        this.player = null;
    }

    public ClientPlayer  getPlayer() {return player;}
    public boolean isBusy()           { return busy; }
    public int getFood()               { return food; }
    public int getPP()                { return pp; }
    public void setPlayer(ClientPlayer player) {
        this.player = player;
        this.busy = true;
    }
    public void clearOrderSlot() {
        this.player = null;
        this.busy = false;
    }

    public int getPosition() {
        return position;
    }
}
