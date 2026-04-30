package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

public interface OfferTrackInterface {
    ArrayList<PlayerInterface> getOrder();

    OfferTileInterface getTileByPlayer(PlayerInterface playerInterface);

    List<OfferTileInterface> getFreeTiles();

    List<OfferTileInterface> getTilesInOrder();

    void initPicks();

    void clearRemainingPicks(boolean upperRow);

    OfferTileInterface getTileById(char tileId)throws PlaceTotemException;
}
