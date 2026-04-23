package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Client Board contains OfferTiles and TurnOrderSlots. */
public class ClientBoard implements Serializable {

    private final ArrayList<ClientOfferTile>     offerTrack;
    private final ArrayList<ClientTurnOrderSlot> turnOrdertile;

    public ClientBoard( ) {
        offerTrack = new ArrayList<>();
        turnOrdertile = new ArrayList<>();
    }

    public List<ClientOfferTile>     getOfferTiles()     { return offerTrack; }
    public List<ClientTurnOrderSlot> getTurnOrderSlots() { return turnOrdertile; }

    // ==================== MUTATION ====================

    public ArrayList<ClientPlayer> getOfferTrackOrder() {
        ArrayList<ClientPlayer> order = new ArrayList<>();
        for (ClientOfferTile tile : offerTrack) {
            if (tile.isBusy()) {
                order.add(tile.getPlayer());
            }
        }
        return order;
    }
    public ClientOfferTile getTileByPlayer(ClientPlayer p) {
        for (ClientOfferTile tile : offerTrack) {
            if (tile.isBusy() && p.equals(tile.getPlayer())) {
                return tile;
            }
        }
        throw new IllegalArgumentException("No tile found for totem: " + p);
    }

    public List<ClientOfferTile> getFreeTiles() {
        return offerTrack.stream()
                .filter(tile -> !tile.isBusy())
                .collect(Collectors.toList());
    }

    public ArrayList<ClientPlayer> getTurnOrderTileOrder() {
        ArrayList<ClientPlayer> order = new ArrayList<>();
        for (ClientTurnOrderSlot slot : turnOrdertile) {
            if (slot.isBusy()) {
                order.add(slot.getPlayer());
            }
        }
        return order;
    }

    public ClientTurnOrderSlot getSlotByPlayer(ClientPlayer p) {
        for (ClientTurnOrderSlot slot : turnOrdertile) {
            if (slot.isBusy() && p.equals(slot.getPlayer())) {
                return slot;
            }
        }
        throw new IllegalArgumentException("No slot found for Player: " + p);
    }
    // ==================== NESTED ====================

    /**OfferTile */
    public static class ClientOfferTile implements Serializable {

        private final char id;
        private final boolean ham;
        private final int numUpArrows;
        private final int numDownArrows;
        private int upRemainingPicks;
        private int downRemainingPicks;
        private boolean busy;
        private ClientPlayer player;


        //constructor
        public ClientOfferTile(OfferTileInterface tile) {
            this.id = tile.getId();
            this.ham = tile.isHam();
            this.numUpArrows = tile.getNumUpArrows();
            this.numDownArrows = tile.getNumDownArrows();
            this.busy = tile.isBusy();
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
        }
        public void clearOfferTile() {
            this.player = null;
            this.busy = false;
        }
    }

    /** TurnOrderSlots. */
    public static class ClientTurnOrderSlot implements Serializable {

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
}