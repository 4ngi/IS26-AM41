package it.polimi.ingsw.is26am41.Network.Client.CModel;

public class ClientTurnOrderSlot {
    private int position;
    private boolean busy;
    private ClientPlayer player;
    private final int food;
    private final int pp;

    /**
     * Creates a turn order slot with its associated rewards.
     *
     * @param position position of the slot in the turn order
     * @param food food awarded by the slot
     * @param pp prestige points awarded by the slot
     */
    public ClientTurnOrderSlot(int position, int food, int pp ) {
        this.position = position;
        this.food = food;
        this.pp = pp;
        this.busy = false;
        this.player = null;
    }

    /**
     * Returns the player currently assigned to this slot.
     *
     * @return assigned player, or {@code null} if the slot is free
     */
    public ClientPlayer  getPlayer() {return player;}

    /**
     * Indicates whether this slot is occupied.
     *
     * @return {@code true} if a player is assigned to the slot
     */
    public boolean isBusy()           { return busy; }

    /**
     * Returns the food reward associated with this slot.
     *
     * @return food reward
     */
    public int getFood()               { return food; }

    /**
     * Returns the prestige point reward associated with this slot.
     *
     * @return prestige point reward
     */
    public int getPP()                { return pp; }

    /**
     * Assigns a player to this turn order slot.
     *
     * @param player player to assign
     */
    public void setPlayer(ClientPlayer player) {
        this.player = player;
        this.busy = true;
    }

    /**
     * Removes the player assigned to this turn order slot.
     */
    public void clearOrderSlot() {
        this.player = null;
        this.busy = false;
    }

    /**
     * Returns the position of this slot in the turn order.
     *
     * @return turn order position
     */
    public int getPosition() {
        return position;
    }
}
