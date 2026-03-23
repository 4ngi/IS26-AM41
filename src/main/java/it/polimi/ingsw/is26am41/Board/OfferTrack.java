package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OfferTrack {

    private final List<OfferTile> tiles;

    public OfferTrack(List<OfferTile> tiles) {
        this.tiles = tiles;
    }

    public ArrayList<Totem> getOrder() {
        ArrayList<Totem> order = new ArrayList<>();
        for (OfferTile tile : tiles) {
            if (tile.isBusy()) {
                order.add(tile.getTotem());
            }
        }
        return order;
    }

    /**
     * Returns the OfferTile currently occupied by the given totem.
     */

    public OfferTile getTileByTotem(Totem totem) {
        for (OfferTile tile : tiles) {
            if (tile.isBusy() && totem.equals(tile.getTotem())) {
                return tile;
            }
        }
        throw new IllegalStateException("No tile found for totem: " + totem);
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
}
