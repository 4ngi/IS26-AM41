package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OfferTrack {

    private final List<OfferTile> tiles;

    public OfferTrack(List<OfferTile> tiles) {
        this.tiles = tiles;
    }

    public ArrayList<Player> getOrder() {
        ArrayList<Player> order = new ArrayList<>();
        for (OfferTile tile : tiles) {
            if (tile.isBusy()) {
                order.add(tile.getPlayer());
            }
        }
        return order;
    }

    /**
     * Returns the OfferTile currently occupied by the given totem.
     */

    public OfferTile getTileByPlayer(Player player) {
        for (OfferTile tile : tiles) {
            if (tile.isBusy() && player.equals(tile.getPlayer())) {
                return tile;
            }
        }
        throw new IllegalStateException("No tile found for totem: " + player);
    }


    /**
     * Returns the list of currently free tiles in A-G order.
     */

    public List<OfferTile> getFreeTiles() {
        return tiles.stream()
                .filter(tile -> !tile.isBusy())
                .collect(Collectors.toList());
    }

    // ── Full list access ──────────────────────────────────────────────────────

    /**
     * @return the complete list of tiles in A-G order.
     * Used by Game.init() and for inspection/testing purposes.
     */

    public List<OfferTile> getTilesInOrder() {
        return tiles;
    }

    public void initPicks() {

    }

    public void clearRemainingPicks(boolean upperRow) {
        //rimuove da tutte le tiles i downremainingpicks o upremainingpick
    }
}
