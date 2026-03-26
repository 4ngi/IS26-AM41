package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.ArrayList;
import java.util.List;

public interface OfferTrackInterface {
    ArrayList<PlayerInterface> getOrder();

    OfferTileInterface getTileByPlayer(PlayerInterface playerInterface);

    List<OfferTileInterface> getFreeTiles();

    List<OfferTileInterface> getTilesInOrder();

    void initPicks();

    void clearRemainingPicks(boolean upperRow);
}
