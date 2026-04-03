package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.ArrayList;

public interface CardRowInterface {

    //get info about row
    int getCharacterCount();
    int getEventCount();
    int getPickableCount();
    boolean isEmpty();
    boolean isUpperRow();

    //tribe cards: add
    void addCharacterCard(CharacterCardInterface characterCardInterface);
    void addEventCard(EventCardInterface eventCardInterface);

    //pickables: remove
    void removeCharacterCard(CharacterCardInterface characterCardInterface);
    void removeBuildingCard(BuildingCardInterface buildingCardInterface);

    //refill rows
    void refill(ArrayList<TribeCardInterface> drawnCards);
    void refillBuildings(ArrayList<BuildingCardInterface> buildingsEra);
    void addCharacters(ArrayList<CharacterCardInterface> characterRow);
    void addEvents(ArrayList<EventCardInterface> eventRow);
    void addBuildings(ArrayList<BuildingCardInterface> buildingRow);

    //shift upper row to lower row
    void shiftRows(CardRowInterface lowerRow);
    void shiftBuildings(CardRowInterface lowerRow);

    //clear rows
    void clearLowerRowPickables();
    void clearLowerRowBuildings();

    //get event row
    ArrayList<EventCardInterface> getEventRow();
}
