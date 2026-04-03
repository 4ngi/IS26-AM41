package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardRowTest {

    private CardRow upperRow;
    private CardRow lowerRow;

    private CharacterCardInterface character;
    private EventCardInterface event;
    private BuildingCardInterface building;

    @BeforeEach
    void setUp() {
        upperRow = new CardRow(true);
        lowerRow = new CardRow(false);

        character = mock(CharacterCardInterface.class);
        event = mock(EventCardInterface.class);
        building = mock(BuildingCardInterface.class);
    }

    // ---------------- BASIC ----------------

    @Test
    void isUpperRowShouldReturnCorrectValue() {
        assertTrue(upperRow.isUpperRow());
        assertFalse(lowerRow.isUpperRow());
    }

    @Test
    void countsShouldBeCorrect() {
        upperRow.addCharacterCard(character);
        upperRow.addEventCard(event);

        assertEquals(1, upperRow.getCharacterCount());
        assertEquals(1, upperRow.getEventCount());
        assertEquals(2, upperRow.getPickableCount());
    }

    // ---------------- ADD / REMOVE ----------------

    @Test
    void addAndRemoveCharacterShouldWork() {
        upperRow.addCharacterCard(character);
        assertEquals(1, upperRow.getCharacterCount());

        upperRow.removeCharacterCard(character);
        assertEquals(0, upperRow.getCharacterCount());
    }

    @Test
    void removeBuildingShouldWork() {
        upperRow.addBuildings(new ArrayList<>() {{ add(building); }});
        upperRow.removeBuildingCard(building);

        assertTrue(upperRow.isEmpty());
    }

    // ---------------- SHIFT ROWS ----------------

    @Test
    void shiftRowsShouldMoveCharactersAndEvents() {
        upperRow.addCharacterCard(character);
        upperRow.addEventCard(event);

        upperRow.shiftRows(lowerRow);

        assertEquals(0, upperRow.getCharacterCount());
        assertEquals(0, upperRow.getEventCount());

        assertEquals(1, lowerRow.getCharacterCount());
        assertEquals(1, lowerRow.getEventCount());
    }

    @Test
    void shiftRowsShouldThrowIfCalledFromLowerRow() {
        assertThrows(IllegalStateException.class,
                () -> lowerRow.shiftRows(upperRow));
    }

    @Test
    void shiftRowsShouldThrowIfTargetIsUpperRow() {
        CardRow anotherUpper = new CardRow(true);

        assertThrows(IllegalStateException.class,
                () -> upperRow.shiftRows(anotherUpper));
    }

    // ---------------- CLEAR LOWER ROW ----------------

    @Test
    void clearLowerRowPickablesShouldWorkOnlyOnLowerRow() {
        lowerRow.addCharacterCard(character);
        lowerRow.addEventCard(event);

        lowerRow.clearLowerRowPickables();

        assertEquals(0, lowerRow.getCharacterCount());
        assertEquals(0, lowerRow.getEventCount());
    }

    @Test
    void clearLowerRowPickablesShouldThrowOnUpperRow() {
        assertThrows(IllegalStateException.class,
                () -> upperRow.clearLowerRowPickables());
    }

    // ---------------- REFILL ----------------

    @Test
    void refillShouldCallAddToRowOnCards() {
        TribeCardInterface card = mock(TribeCardInterface.class);
        ArrayList<TribeCardInterface> cards = new ArrayList<>();
        cards.add(card);

        upperRow.refill(cards);

        verify(card).addToRow(upperRow);
    }

    // ---------------- BUILDINGS ----------------

    @Test
    void shiftBuildingsShouldMoveBuildingsCorrectly() {
        ArrayList<BuildingCardInterface> list = new ArrayList<>();
        list.add(building);

        upperRow.addBuildings(list);

        upperRow.shiftBuildings(lowerRow);

        assertTrue(upperRow.isEmpty());
    }

    @Test
    void shiftBuildingsShouldThrowIfInvalidRows() {
        assertThrows(IllegalStateException.class,
                () -> lowerRow.shiftBuildings(upperRow));

        CardRow anotherUpper = new CardRow(true);

        assertThrows(IllegalStateException.class,
                () -> upperRow.shiftBuildings(anotherUpper));
    }

    @Test
    void refillBuildingsShouldWorkOnlyOnUpperRow() {
        ArrayList<BuildingCardInterface> list = new ArrayList<>();
        list.add(building);

        upperRow.refillBuildings(list);

        assertFalse(upperRow.isEmpty());
    }

    @Test
    void refillBuildingsShouldThrowOnLowerRow() {
        ArrayList<BuildingCardInterface> list = new ArrayList<>();

        assertThrows(IllegalStateException.class,
                () -> lowerRow.refillBuildings(list));
    }

    // ---------------- EMPTY ----------------

    @Test
    void isEmptyShouldReturnTrueOnlyWhenCharacterAndBuildingAreEmpty() {
        assertTrue(upperRow.isEmpty());

        upperRow.addCharacterCard(character);
        assertFalse(upperRow.isEmpty());
    }

    // ---------------- COPY METHODS ----------------

    @Test
    void getEventRowShouldReturnCopy() {
        upperRow.addEventCard(event);

        ArrayList<EventCardInterface> copy = upperRow.getEventRow();

        assertEquals(1, copy.size());

        copy.clear();

        // original should not change
        assertEquals(1, upperRow.getEventCount());
    }

    @Test
    void addCharactersAndEventsAndBuildingsShouldWork() {
        ArrayList<CharacterCardInterface> chars = new ArrayList<>();
        chars.add(character);

        ArrayList<EventCardInterface> events = new ArrayList<>();
        events.add(event);

        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building);

        upperRow.addCharacters(chars);
        upperRow.addEvents(events);
        upperRow.addBuildings(buildings);

        assertEquals(1, upperRow.getCharacterCount());
        assertEquals(1, upperRow.getEventCount());
        assertFalse(upperRow.isEmpty());
    }

    @Test
    void clearLowerRowBuildingsShouldClearBuildings() {
        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building);

        upperRow.addBuildings(buildings);

        upperRow.clearLowerRowBuildings();

        assertTrue(upperRow.isEmpty());
    }
}