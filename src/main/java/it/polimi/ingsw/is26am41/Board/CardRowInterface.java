package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.ArrayList;

public interface CardRowInterface {
    ArrayList<EventCardInterface> getEventRow();

    boolean isUpperRow();

    //tribe cards
    void addCharacterCard(CharacterCardInterface characterCardInterface);

    void addEventCard(EventCardInterface eventCardInterface);

    //pickables
    void removeCharacterCard(CharacterCardInterface characterCardInterface);

    void removeBuildingCard(BuildingCardInterface buildingCardInterface);

    // va chiamata così: upperRow.shiftUpToLowRow(CardRow lowerRow)
    void shiftRows(CardRowInterface lowerRow);

    void clearLowerRow();

    void refill(ArrayList<TribeCardInterface> drawnCards);

    // va chiamata cosi:  upperRow.shiftBuildings(CardRow lowerRow)
    void shiftBuildings(CardRowInterface lowerRow);

    void refillBuildings(ArrayList<BuildingCardInterface> buildingsEra);

    boolean isEmpty();

    void discardBuildings();


    void addCharacters(ArrayList<CharacterCardInterface> characterRow);

    void addEvents(ArrayList<EventCardInterface> eventRow);

    void addBuildings(ArrayList<BuildingCardInterface> buildingRow);
}
