package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;

import java.util.ArrayList;
import java.util.List;

public interface CardRowInterface {

    //get info about row
    int getCharacterCount();
    boolean isEmpty();
    boolean isUpperRow();

    //tribe cards: add
    void addCharacterCard(CharacterInterface characterInterface);
    void addEventCard(EventInterface eventInterface);

    void addSustenanceCard(EventInterface e);

    //pickables: remove
    void removeCharacterCard(CharacterInterface characterInterface);
    void removeBuildingCard(BuildingInterface buildingInterface);

    //refill rows
    void refill(ArrayList<TribeCardInterface> drawnCards);
    void refillBuildings(ArrayList<BuildingInterface> buildingsEra);
    void addCharacters(ArrayList<CharacterInterface> characterRow);
    void addEvents(ArrayList<EventInterface> eventRow);
    void addBuildings(ArrayList<BuildingInterface> buildingRow);

    //shift upper row to lower row
    void shiftRow(CardRowInterface lowerRow);
    void shiftBuildings(CardRowInterface lowerRow);

    //clear rows
    void clearLowerRowTribeCards();
    void clearLowerRowBuildings();
    void clearSustenances();
    void clearEvents();

    //get rows
    ArrayList<CharacterInterface> getCharacterRow();
    ArrayList<BuildingInterface> getBuildingRow();
    ArrayList<EventInterface> getEventRow();
    ArrayList<EventInterface> getSustenanceRow();

    Pickable getCardById(int cardId);

    List<Integer> getCharacterCards();

    List<Integer> getBuildingCardIds();

    List<Integer> getEventCardIds();

    List<Integer> getSustenanceCardIds();

    boolean containsCard(int cardId);
}
