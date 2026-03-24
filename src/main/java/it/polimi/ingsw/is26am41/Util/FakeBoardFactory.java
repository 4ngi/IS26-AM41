package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Cards.BuildingDeck;
import it.polimi.ingsw.is26am41.Cards.FakeTribeDeck;
import it.polimi.ingsw.is26am41.Cards.TribeDeckInterface;

public class FakeBoardFactory implements BoardFactoryInterface{
    @Override
    public TribeDeckInterface buildTribeDeck(int numPlayers) {
        return new FakeTribeDeck();
    }

    @Override
    public BuildingDeck buildBuildingDeck(int numPlayers) {
        return null;
    }

    @Override
    public OfferTrack buildOfferTrack(int numPlayers) {
        return null;
    }

    @Override
    public TurnOrderTile buildTurnOrderTile(int numPlayers) {
        return null;
    }
}
