package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Cards.BuildingCard;
import it.polimi.ingsw.is26am41.Cards.TribeCard;

import java.util.Collections;
import java.util.List;

public class CardRepository {
    private final List<TribeCard> tribeCards;    // CharacterCard + EventCard insieme
    private final List<BuildingCard> buildingCards;
    private final List<OfferTile> offerTiles;
    private final List<TurnOrderTile> turnOrderTiles;


    public CardRepository() {
        //fare parsing del json
        turnOrderTiles = null;
        buildingCards = null;
        offerTiles = null;
        tribeCards = null;
    }

    public List<TribeCard> getTribeCards() { return Collections.unmodifiableList(tribeCards); }
    public List<BuildingCard> getBuildingCards() { return Collections.unmodifiableList(buildingCards); }
    public List<OfferTile> getOfferTiles() { return Collections.unmodifiableList(offerTiles); }
    public List<TurnOrderTile> getTurnOrderTiles() { return Collections.unmodifiableList(turnOrderTiles); }
}
