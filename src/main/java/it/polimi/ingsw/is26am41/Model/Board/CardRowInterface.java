package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines the operations available on a row of cards on the game board.
 */
public interface CardRowInterface {

    /**
     * Returns the number of character cards in the row.
     *
     * @return the number of character cards
     */
    int getCharacterCount();
    /**
     * Indicates whether the row contains no character or building cards.
     *
     * @return {@code true} if the row is empty
     */
    boolean isEmpty();
    /**
     * Indicates whether this is the upper row.
     *
     * @return {@code true} if this is the upper row
     */
    boolean isUpperRow();

    /**
     * Adds a character card to the row.
     *
     * @param characterInterface the character card to add
     */
    void addCharacterCard(CharacterInterface characterInterface);
    /**
     * Adds an event card to the row.
     *
     * @param eventInterface the event card to add
     */
    void addEventCard(EventInterface eventInterface);

    /**
     * Adds a sustenance card to the row.
     *
     * @param e the sustenance card to add
     */
    void addSustenanceCard(EventInterface e);

    /**
     * Removes a character card from the row.
     *
     * @param characterInterface the character card to remove
     */
    void removeCharacterCard(CharacterInterface characterInterface);
    /**
     * Removes a building card from the row.
     *
     * @param buildingInterface the building card to remove
     */
    void removeBuildingCard(BuildingInterface buildingInterface);

    /**
     * Adds drawn tribe cards to the row.
     *
     * @param drawnCards the tribe cards to add
     */
    void refill(ArrayList<TribeCardInterface> drawnCards);
    /**
     * Adds building cards to the row.
     *
     * @param buildingsEra the building cards to add
     */
    void refillBuildings(ArrayList<BuildingInterface> buildingsEra);
    /**
     * Adds all provided character cards to the row.
     *
     * @param characterRow the character cards to add
     */
    void addCharacters(ArrayList<CharacterInterface> characterRow);
    /**
     * Adds all provided event cards to the row.
     *
     * @param eventRow the event cards to add
     */
    void addEvents(ArrayList<EventInterface> eventRow);
    /**
     * Adds all provided building cards to the row.
     *
     * @param buildingRow the building cards to add
     */
    void addBuildings(ArrayList<BuildingInterface> buildingRow);

    /**
     * Moves tribe cards from this upper row to the specified lower row.
     *
     * @param lowerRow the lower row receiving the cards
     */
    void shiftRow(CardRowInterface lowerRow);
    /**
     * Moves building cards from this upper row to the specified lower row.
     *
     * @param lowerRow the lower row receiving the cards
     */
    void shiftBuildings(CardRowInterface lowerRow);

    /**
     * Removes all tribe cards from the lower row.
     */
    void clearLowerRowTribeCards();
    /**
     * Removes all building cards from the lower row.
     */
    void clearLowerRowBuildings();
    /**
     * Removes all sustenance cards from the row.
     */
    void clearSustenances();
    /**
     * Removes all event cards from the row.
     */
    void clearEvents();

    /**
     * Returns the character cards in the row.
     *
     * @return the character cards
     */
    ArrayList<CharacterInterface> getCharacterRow();
    /**
     * Returns the building cards in the row.
     *
     * @return the building cards
     */
    ArrayList<BuildingInterface> getBuildingRow();
    /**
     * Returns the event cards in the row.
     *
     * @return the event cards
     */
    ArrayList<EventInterface> getEventRow();
    /**
     * Returns the sustenance cards in the row.
     *
     * @return the sustenance cards
     */
    ArrayList<EventInterface> getSustenanceRow();

    /**
     * Retrieves a pickable card by its identifier.
     *
     * @param cardId the card identifier
     * @return the matching pickable card
     */
    Pickable getCardById(int cardId);

    /**
     * Returns the identifiers of the character cards in the row.
     *
     * @return the character card identifiers
     */
    List<Integer> getCharacterCards();

    /**
     * Returns the identifiers of the building cards in the row.
     *
     * @return the building card identifiers
     */
    List<Integer> getBuildingCardIds();

    /**
     * Returns the identifiers of the event cards in the row.
     *
     * @return the event card identifiers
     */
    List<Integer> getEventCardIds();

    /**
     * Returns the identifiers of the sustenance cards in the row.
     *
     * @return the sustenance card identifiers
     */
    List<Integer> getSustenanceCardIds();

    /**
     * Checks whether a card with the specified identifier is present.
     *
     * @param cardId the card identifier
     * @return {@code true} if the card is present
     */
    boolean containsCard(int cardId);
}
