package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Model.Board.CardRow;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardRowTest {

    private CardRow upperRow;
    private CardRow lowerRow;

    private CharacterInterface character;
    private EventInterface event;
    private BuildingInterface building;

    @BeforeEach
    void setUp() {
        upperRow = new CardRow(true);
        lowerRow = new CardRow(false);

        character = mock(CharacterInterface.class);
        event = mock(EventInterface.class);
        building = mock(BuildingInterface.class);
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

        assertEquals(1, upperRow.getCharacterCount());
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
    void shiftRowsShouldMoveCharacters() {
        upperRow.addCharacterCard(character);

        upperRow.shiftRow(lowerRow);

        assertEquals(0, upperRow.getCharacterCount());

        assertEquals(1, lowerRow.getCharacterCount());
    }

    @Test
    void shiftRowsShouldThrowIfCalledFromLowerRow() {
        assertThrows(IllegalStateException.class,
                () -> lowerRow.shiftRow(upperRow));
    }

    @Test
    void shiftRowsShouldThrowIfTargetIsUpperRow() {
        CardRow anotherUpper = new CardRow(true);

        assertThrows(IllegalStateException.class,
                () -> upperRow.shiftRow(anotherUpper));
    }

    // ---------------- CLEAR LOWER ROW ----------------

    @Test
    void clearLowerRowPickablesShouldWorkOnlyOnLowerRow() {
        lowerRow.addCharacterCard(character);

        lowerRow.clearLowerRowTribeCards();

        assertEquals(0, lowerRow.getCharacterCount());
    }

    @Test
    void clearLowerRowPickablesShouldThrowOnUpperRow() {
        assertThrows(IllegalStateException.class,
                () -> upperRow.clearLowerRowTribeCards());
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
        ArrayList<BuildingInterface> list = new ArrayList<>();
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
        ArrayList<BuildingInterface> list = new ArrayList<>();
        list.add(building);

        upperRow.refillBuildings(list);

        assertFalse(upperRow.isEmpty());
    }

    @Test
    void refillBuildingsShouldThrowOnLowerRow() {
        ArrayList<BuildingInterface> list = new ArrayList<>();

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

        ArrayList<EventInterface> copy = upperRow.getEventRow();

        assertEquals(1, copy.size());

        copy.clear();

    }

    @Test
    void addCharactersAndEventsAndBuildingsShouldWork() {
        ArrayList<CharacterInterface> chars = new ArrayList<>();
        chars.add(character);

        ArrayList<EventInterface> events = new ArrayList<>();
        events.add(event);

        ArrayList<BuildingInterface> buildings = new ArrayList<>();
        buildings.add(building);

        upperRow.addCharacters(chars);
        upperRow.addEvents(events);
        upperRow.addBuildings(buildings);

        assertEquals(1, upperRow.getCharacterCount());
        assertFalse(upperRow.isEmpty());
    }

    @Test
    void clearLowerRowBuildingsShouldClearBuildings() {
        ArrayList<BuildingInterface> buildings = new ArrayList<>();
        buildings.add(building);

        upperRow.addBuildings(buildings);

        upperRow.clearLowerRowBuildings();

        assertTrue(upperRow.isEmpty());
    }
}