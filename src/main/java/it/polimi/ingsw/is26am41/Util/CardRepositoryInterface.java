package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;

import java.util.List;

public interface CardRepositoryInterface {

    List<CharacterCardInterface> getAllCharacterCards();

    List<EventCardInterface> getAllEventCards();

    List<BuildingCardInterface> getAllBuildingCards();

    List<OfferTileInterface> getAllOfferTiles();

    List<TurnOrderTileInterface> getAllTurnOrderTiles();
}