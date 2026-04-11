package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.List;

public interface CardRepositoryInterface {
    List<TribeCardInterface> getTribeCards();

    List<BuildingCardInterface> getBuildingCards();

    List<OfferTileInterface> getOfferTiles();

    List<TurnOrderTileInterface> getTurnOrderTiles();
}
