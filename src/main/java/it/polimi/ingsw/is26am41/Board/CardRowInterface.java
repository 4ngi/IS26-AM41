package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.ArrayList;

public interface CardRowInterface {

    //get info about row
    int getCharacterCount();
    boolean isEmpty();
    boolean isUpperRow();

    //tribe cards: add
    void addCharacterCard(CharacterCardInterface characterCardInterface);
    void addEventCard(EventCardInterface eventCardInterface);

    void addSustenanceCard(EventCardInterface e);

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
    void shiftRow(CardRowInterface lowerRow);
    void shiftBuildings(CardRowInterface lowerRow);

    //clear rows
    void clearLowerRowTribeCards();
    void clearLowerRowBuildings();

    //get event row
    ArrayList<EventCardInterface> getEventRow();
    ArrayList<EventCardInterface> getSustenanceRow();
}
