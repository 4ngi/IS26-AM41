package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OfferTrack implements OfferTrackInterface {

    private final List<OfferTileInterface> tiles;

    public OfferTrack(List<OfferTileInterface> tiles) {
        this.tiles = tiles;
    }

    @Override
    public ArrayList<PlayerInterface> getOrder() {
        ArrayList<PlayerInterface> order = new ArrayList<>();
        for (OfferTileInterface tile : tiles) {
            if (tile.isBusy()) {
                order.add(tile.getPlayer());
            }
        }
        return order;
    }

    /**
     * Returns the OfferTile currently occupied by the given player.
     */

    @Override
    public OfferTileInterface getTileByPlayer(PlayerInterface playerInterface) {
        for (OfferTileInterface tile : tiles) {
            if (tile.isBusy() && playerInterface.equals(tile.getPlayer())) {
                return tile;
            }
        }
        throw new IllegalArgumentException("No tile found for totem: " + playerInterface);
    }


    /**
     * Returns the list of currently free tiles in A-G order.
     */

    @Override
    public List<OfferTileInterface> getFreeTiles() {
        return tiles.stream()
                .filter(tile -> !tile.isBusy())
                .collect(Collectors.toList());
    }

    /**
     * @return the complete list of tiles in A-G order.
     * Used by Game.init() and for inspection/testing purposes.
     */

    @Override
    public List<OfferTileInterface> getTilesInOrder() {
        return tiles;
    }

    @Override
    public void initPicks() {
        tiles.forEach(OfferTileInterface::initPicks);
    }

    @Override
    public void clearRemainingPicks(boolean upperRow) {
        tiles.forEach(tile -> tile.clearRemainingPicks(upperRow));//rimuove da tutte le tiles i downremainingpicks o upremainingpick
    }

    @Override
    public OfferTileInterface getTileById(char tileId) throws PlaceTotemException {
        for (OfferTileInterface tile : tiles) {
            if (tile.getId() ==  tileId)
                return tile;
        }
        throw new PlaceTotemException("No tile found");
    }
}
