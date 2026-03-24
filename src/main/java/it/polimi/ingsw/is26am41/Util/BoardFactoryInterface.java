package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Cards.BuildingDeck;
import it.polimi.ingsw.is26am41.Cards.TribeDeckInterface;

public interface BoardFactoryInterface {
    public TribeDeckInterface buildTribeDeck(int numPlayers);
    public BuildingDeck buildBuildingDeck(int numPlayers);
    public OfferTrack buildOfferTrack(int numPlayers);
    public TurnOrderTile buildTurnOrderTile(int numPlayers);
}
