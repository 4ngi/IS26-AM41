package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.Collections;
import java.util.List;

public class CardRepository implements CardRepositoryInterface {
    private final List<TribeCardInterface> tribeCardInterfaces;    // CharacterCard + EventCard insieme
    private final List<BuildingCardInterface> buildingCardInterfaces;
    private final List<OfferTileInterface> offerTileInterfaces;
    private final List<TurnOrderTileInterface> turnOrderTileInterfaces;


    public CardRepository() {
        //fare parsing del json
        turnOrderTileInterfaces = null;
        buildingCardInterfaces = null;
        offerTileInterfaces = null;
        tribeCardInterfaces = null;
    }

    @Override
    public List<TribeCardInterface> getTribeCards() { return Collections.unmodifiableList(tribeCardInterfaces); }
    @Override
    public List<BuildingCardInterface> getBuildingCards() { return Collections.unmodifiableList(buildingCardInterfaces); }
    @Override
    public List<OfferTileInterface> getOfferTiles() { return Collections.unmodifiableList(offerTileInterfaces); }
    @Override
    public List<TurnOrderTileInterface> getTurnOrderTiles() { return Collections.unmodifiableList(turnOrderTileInterfaces); }
}
