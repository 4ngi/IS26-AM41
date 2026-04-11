package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTrackInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeckInterface;

public class BoardFactory implements BoardFactoryInterface {
    private final CardRepositoryInterface repository;

    public BoardFactory(CardRepositoryInterface repository) {
        this.repository = repository;
    }
    @Override
    public TribeDeckInterface buildTribeDeck(int numPlayers){
        return null;
    }
    @Override
    public BuildingDeckInterface buildBuildingDeck(int numPlayers){
        return null;
    }
    @Override
    public OfferTrackInterface buildOfferTrack(int numPlayers){
        return null;
    }
    @Override
    public TurnOrderTileInterface buildTurnOrderTile(int numPlayers){
        return null;
    }

}
