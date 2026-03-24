package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Cards.BuildingDeck;
import it.polimi.ingsw.is26am41.Cards.TribeDeck;

public class BoardFactory {
    private final CardRepository repository;

    public BoardFactory(CardRepository repository) {
        this.repository = repository;
    }
    public TribeDeck buildTribeDeck(int numPlayers){
        return null;
    }
    public BuildingDeck buildBuildingDeck(int numPlayers){
        return null;
    }
    public OfferTrack buildOfferTrack(int numPlayers){
        return null;
    }
    public TurnOrderTile buildTurnOrderTile(int numPlayers){
        return null;
    }

}
