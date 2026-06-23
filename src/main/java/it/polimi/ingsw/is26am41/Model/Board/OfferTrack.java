package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents the offer track containing the tiles available to players.
 */
public class OfferTrack implements OfferTrackInterface {

    private final List<OfferTileInterface> tiles;

    /**
     * Creates an offer track with the provided tiles.
     *
     * @param tiles the tiles that compose the offer track
     */
    public OfferTrack(List<OfferTileInterface> tiles) {
        this.tiles = tiles;
    }

    /**
     * Returns the players ordered by their occupied tile position.
     *
     * @return the players currently placed on the offer track
     */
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
     * Returns the tile occupied by the specified player.
     *
     * @param playerInterface the player to search for
     * @return the tile occupied by the player
     * @throws IllegalArgumentException if the player does not occupy any tile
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
     * Returns all currently unoccupied tiles.
     *
     * @return the free offer tiles in track order
     */
    @Override
    public List<OfferTileInterface> getFreeTiles() {
        return tiles.stream()
                .filter(tile -> !tile.isBusy())
                .collect(Collectors.toList());
    }

    /**
     * Returns all tiles in track order.
     *
     * @return the offer tiles in track order
     */
    @Override
    public List<OfferTileInterface> getTilesInOrder() {
        return tiles;
    }

    /**
     * Initializes the available picks on every tile in the track.
     */
    @Override
    public void initPicks() {
        tiles.forEach(OfferTileInterface::initPicks);
    }

    /**
     * Clears the remaining picks on every tile for the specified row.
     *
     * @param upperRow whether to clear picks for the upper row
     */
    @Override
    public void clearRemainingPicks(boolean upperRow) {
        tiles.forEach(tile -> tile.clearRemainingPicks(upperRow));//rimuove da tutte le tiles i downremainingpicks o upremainingpick
    }

    /**
     * Returns the tile with the specified identifier.
     *
     * @param tileId the tile identifier
     * @return the matching offer tile
     * @throws PlaceTotemException if no tile has the specified identifier
     */
    @Override
    public OfferTileInterface getTileById(char tileId) throws PlaceTotemException {
        for (OfferTileInterface tile : tiles) {
            if (tile.getId() ==  tileId)
                return tile;
        }
        throw new PlaceTotemException("No tile found");
    }
}
