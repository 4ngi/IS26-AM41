package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Board.OfferTrackInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeckInterface;

public interface BoardFactoryInterface {
    TribeDeckInterface buildTribeDeck(int numPlayers);

    BuildingDeckInterface buildBuildingDeck(int numPlayers);

    OfferTrackInterface buildOfferTrack(int numPlayers);

    TurnOrderTileInterface buildTurnOrderTile(int numPlayers);
}
