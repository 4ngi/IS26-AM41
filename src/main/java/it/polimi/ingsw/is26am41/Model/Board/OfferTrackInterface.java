package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines the operations available on the offer track of the game board.
 */
public interface OfferTrackInterface {
    /**
     * Returns the players ordered by their position on the offer track.
     *
     * @return the players in offer-track order
     */
    ArrayList<PlayerInterface> getOrder();

    /**
     * Returns the offer tile occupied by the specified player.
     *
     * @param playerInterface the player assigned to the tile
     * @return the tile occupied by the player
     */
    OfferTileInterface getTileByPlayer(PlayerInterface playerInterface);

    /**
     * Returns all currently unoccupied offer tiles.
     *
     * @return the free offer tiles
     */
    List<OfferTileInterface> getFreeTiles();

    /**
     * Returns the offer tiles in board order.
     *
     * @return the ordered offer tiles
     */
    List<OfferTileInterface> getTilesInOrder();

    /**
     * Initializes the available picks for every tile in the track.
     */
    void initPicks();

    /**
     * Clears the remaining picks on every tile for the specified row.
     *
     * @param upperRow whether to clear picks for the upper row
     */
    void clearRemainingPicks(boolean upperRow);

    /**
     * Retrieves an offer tile by its identifier.
     *
     * @param tileId the tile identifier
     * @return the matching offer tile
     * @throws PlaceTotemException if no matching tile is available
     */
    OfferTileInterface getTileById(char tileId)throws PlaceTotemException;
}
