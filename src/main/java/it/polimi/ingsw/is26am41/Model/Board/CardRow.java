package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one row of cards on the game board.
 */
public class CardRow implements CardRowInterface {
    private ArrayList<CharacterInterface> characterRow;
    private ArrayList<EventInterface> eventRow;
    private ArrayList<EventInterface> sustenanceRow;
    private ArrayList<BuildingInterface> buildingRow;
    private boolean upperRow;

    /**
     * Creates an empty card row.
     *
     * @param upperRow whether this is the upper row of the board
     */
    public CardRow(boolean upperRow) {
        this.upperRow = upperRow;
        this.characterRow = new ArrayList<>();
        this.eventRow = new ArrayList<>();
        this.sustenanceRow = new ArrayList<>();
        this.buildingRow = new ArrayList<>();
    }

    /**
     * Returns the number of character cards in the row.
     *
     * @return the number of character cards
     */
    @Override
    public int getCharacterCount() {
        return characterRow.size();
    }

    /**
     * Returns a copy of the event cards in the row.
     *
     * @return the event cards
     */
    @Override
    public ArrayList<EventInterface> getEventRow(){
        return new ArrayList<>(eventRow);
    }

    /**
     * Returns a copy of the sustenance cards in the row.
     *
     * @return the sustenance cards
     */
    @Override
    public ArrayList<EventInterface> getSustenanceRow(){
        return new ArrayList<>(sustenanceRow);
    }

    /**
     * Returns a copy of the character cards in the row.
     *
     * @return the character cards
     */
    @Override
    public ArrayList<CharacterInterface> getCharacterRow() {
        return new ArrayList<>(characterRow);
    }

    /**
     * Returns a copy of the building cards in the row.
     *
     * @return the building cards
     */
    @Override
    public ArrayList<BuildingInterface> getBuildingRow() {
        return new ArrayList<>(buildingRow);
    }

    /**
     * Retrieves a pickable card by its identifier.
     *
     * @param cardId the card identifier
     * @return the matching character or building card
     * @throws RuntimeException if no matching card is found
     */
    @Override
    public Pickable getCardById(int cardId) {
        for (CharacterInterface character : characterRow) {
            if (character.getId() == cardId)
                return character;
        }
        for (BuildingInterface building : buildingRow) {
            if (building.getId() == cardId)
                return building;
        }
        throw new RuntimeException("Card not found");
    }

    /**
     * Returns the identifiers of the character cards in the row.
     *
     * @return the character card identifiers
     */
    @Override
    public List<Integer> getCharacterCards() {
        List<Integer> ids = new ArrayList<>();

        for (CharacterInterface character : characterRow) {
            ids.add(character.getId());
        }

        return ids;
    }

    /**
     * Returns the identifiers of the building cards in the row.
     *
     * @return the building card identifiers
     */
    @Override
    public List<Integer> getBuildingCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (BuildingInterface building : buildingRow) {
            ids.add(building.getId());
        }

        return ids;
    }

    /**
     * Returns the identifiers of the event cards in the row.
     *
     * @return the event card identifiers
     */
    @Override
    public List<Integer> getEventCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (EventInterface event : eventRow) {
            ids.add(event.getId());
        }

        return ids;
    }

    /**
     * Returns the identifiers of the sustenance cards in the row.
     *
     * @return the sustenance card identifiers
     */
    @Override
    public List<Integer> getSustenanceCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (EventInterface event : sustenanceRow) {
            ids.add(event.getId());
        }

        return ids;
    }

    /**
     * Indicates whether this is the upper row.
     *
     * @return {@code true} if this is the upper row
     */
    @Override
    public boolean isUpperRow(){
        return upperRow;
    }

    //tribe cards
    /**
     * Adds a character card to the row.
     *
     * @param characterInterface the character card to add
     */
    @Override
    public void addCharacterCard(CharacterInterface characterInterface){characterRow.add(characterInterface);}
    /**
     * Adds an event card to the row.
     *
     * @param e the event card to add
     */
    @Override
    public void addEventCard(EventInterface e){
        eventRow.add(e);
    }
    /**
     * Adds a sustenance card to the row.
     *
     * @param s the sustenance card to add
     */
    @Override
    public void addSustenanceCard(EventInterface s) {sustenanceRow.add(s); }

    //pickables
    /**
     * Removes a character card from the row.
     *
     * @param characterInterface the character card to remove
     */
    @Override
    public void removeCharacterCard(CharacterInterface characterInterface){
        characterRow.remove(characterInterface);
    }
    /**
     * Removes a building card from the row.
     *
     * @param buildingInterface the building card to remove
     */
    @Override
    public void removeBuildingCard(BuildingInterface buildingInterface){
        buildingRow.remove(buildingInterface);
    }

    /**
     * Moves all tribe cards from this upper row to the specified lower row.
     *
     * @param lowerRow the lower row receiving the cards
     * @throws IllegalArgumentException if this row is not upper or the target row is upper
     */
    // va chiamata così: upperRow.shiftUpToLowRow(CardRow lowerRow)
    @Override
    public void shiftRow(CardRowInterface lowerRow) {
        if (!this.upperRow || lowerRow.isUpperRow()) {
            throw new IllegalArgumentException("shiftRow must be called on upperRow with a lowerRow as argument");
        }
        lowerRow.addCharacters(this.characterRow);
        lowerRow.addEvents(this.eventRow);
        lowerRow.addEvents(this.sustenanceRow);

        this.characterRow.clear();
        this.eventRow.clear();
        this.sustenanceRow.clear();
    }

    /**
     * Removes all tribe cards from this lower row.
     *
     * @throws IllegalStateException if called on an upper row
     */
    @Override
    public void clearLowerRowTribeCards(){
        if (upperRow) {
            throw new IllegalStateException("clearLowerRowTribeCards called on upperRow");
        }
        characterRow.clear();
        eventRow.clear();
        sustenanceRow.clear();
    }

    /**
     * Adds the drawn tribe cards to this row.
     *
     * @param drawnCards the tribe cards to add
     */
    @Override
    public void refill(ArrayList<TribeCardInterface> drawnCards){
        for (TribeCardInterface card : drawnCards) {
            card.addToRow(this);
        }
    }

    /**
     * Moves all building cards from this upper row to the specified lower row.
     *
     * @param lowerRow the lower row receiving the cards
     * @throws IllegalArgumentException if this row is not upper or the target row is upper
     */
    // va chiamata cosi:  upperRow.shiftBuildings(CardRow lowerRow)
    @Override
    public void shiftBuildings(CardRowInterface lowerRow){
        if (!this.upperRow || lowerRow.isUpperRow()) {
            throw new IllegalArgumentException("shiftBuildings must be called on upperRow with a lowerRow as argument");
        }
        lowerRow.addBuildings(this.buildingRow);
        this.buildingRow.clear();
    }

    /**
     * Adds building cards to this upper row.
     *
     * @param buildingsEra the building cards to add
     * @throws IllegalStateException if called on a lower row
     */
    @Override
    public void refillBuildings(ArrayList<BuildingInterface> buildingsEra){
        if (!upperRow) {
            throw new IllegalStateException("refillBuildings called on lowerRow");
        }
        buildingRow.addAll(buildingsEra);
    }

    /**
     * Indicates whether the row has no character or building cards.
     *
     * @return {@code true} if the row is empty
     */
    @Override
    public boolean isEmpty() {
        return characterRow.isEmpty() && buildingRow.isEmpty();
    }

    /**
     * Removes all building cards from the row.
     */
    @Override
    public void clearLowerRowBuildings() {
        buildingRow.clear();
    }

    /**
     * Removes all sustenance cards from the row.
     */
    @Override
    public void clearSustenances() {
        sustenanceRow.clear();
    }

    /**
     * Removes all event cards from the row.
     */
    @Override
    public void clearEvents() {
        eventRow.clear();
    }

    /**
     * Adds all provided character cards to the row.
     *
     * @param characterRow the character cards to add
     */
    @Override
    public void addCharacters(ArrayList<CharacterInterface> characterRow) {
        this.characterRow.addAll(characterRow);
    }

    /**
     * Adds all provided event cards to the row.
     *
     * @param eventRow the event cards to add
     */
    @Override
    public void addEvents(ArrayList<EventInterface> eventRow) {
        for (EventInterface event : eventRow) {
            event.addToRow(this);
        }
    }

    /**
     * Adds all provided building cards to the row.
     *
     * @param buildingRow the building cards to add
     */
    @Override
    public void addBuildings(ArrayList<BuildingInterface> buildingRow) {
        this.buildingRow.addAll(buildingRow);
    }

    /**
     * Checks whether a character or building card with the specified identifier is present.
     *
     * @param cardId the card identifier
     * @return {@code true} if the card is present
     */
    @Override
    public boolean containsCard(int cardId) {
        for (CharacterInterface character : characterRow) {
            if (character.getId() == cardId) return true;
        }
        for (BuildingInterface building : buildingRow) {
            if (building.getId() == cardId) return true;
        }
        return false;
    }
}
