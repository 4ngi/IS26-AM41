package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CardRow}.
 */
@ExtendWith(MockitoExtension.class)
class CardRowTest {

    /** Mocked character cards used in row tests. */
    @Mock
    private CharacterInterface characterA;

    @Mock
    private CharacterInterface characterB;

    /** Mocked building cards used in row tests. */
    @Mock
    private BuildingInterface buildingA;

    @Mock
    private BuildingInterface buildingB;

    /** Mocked event cards used in row tests. */
    @Mock
    private EventInterface eventA;

    @Mock
    private EventInterface eventB;

    /** Mocked tribe cards used to test row refilling. */
    @Mock
    private TribeCardInterface tribeCardA;

    @Mock
    private TribeCardInterface tribeCardB;

    /** Upper row used in tests requiring an upper card row. */
    private CardRow upperRow;

    /** Lower row used in tests requiring a lower card row. */
    private CardRow lowerRow;

    /** Identifier assigned to the first character. */
    private static final int CHARACTER_A_ID = 10;

    /** Identifier assigned to the second character. */
    private static final int CHARACTER_B_ID = 11;

    /** Identifier assigned to the first building. */
    private static final int BUILDING_A_ID = 20;

    /** Identifier assigned to the second building. */
    private static final int BUILDING_B_ID = 21;

    /** Identifier assigned to the first event. */
    private static final int EVENT_A_ID = 30;

    /** Identifier assigned to the second event. */
    private static final int EVENT_B_ID = 31;

    /**
     * Creates fresh upper and lower rows before every test.
     */
    @BeforeEach
    void setUp() {
        upperRow = new CardRow(true);
        lowerRow = new CardRow(false);
    }

    /**
     * Verifies that a newly created upper row is marked as upper and contains no cards.
     */
    @Test
    @DisplayName("constructor_WhenUpperRowCreated_InitializesEmptyUpperRow")
    void constructor_WhenUpperRowCreated_InitializesEmptyUpperRow() {
        assertTrue(upperRow.isUpperRow());
        assertEquals(0, upperRow.getCharacterCount());
        assertTrue(upperRow.getCharacterRow().isEmpty());
        assertTrue(upperRow.getEventRow().isEmpty());
        assertTrue(upperRow.getSustenanceRow().isEmpty());
        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that a newly created lower row is marked as lower.
     */
    @Test
    @DisplayName("constructor_WhenLowerRowCreated_InitializesLowerRow")
    void constructor_WhenLowerRowCreated_InitializesLowerRow() {
        assertFalse(lowerRow.isUpperRow());
    }

    /**
     * Verifies that adding characters updates the character row and character count.
     */
    @Test
    @DisplayName("addCharacterCard_WhenCalled_AddsCharacterToRow")
    void addCharacterCard_WhenCalled_AddsCharacterToRow() {
        upperRow.addCharacterCard(characterA);

        assertEquals(1, upperRow.getCharacterCount());
        assertEquals(List.of(characterA), upperRow.getCharacterRow());
    }

    /**
     * Verifies that removing a character removes it from the row.
     */
    @Test
    @DisplayName("removeCharacterCard_WhenCharacterExists_RemovesCharacterFromRow")
    void removeCharacterCard_WhenCharacterExists_RemovesCharacterFromRow() {
        upperRow.addCharacterCard(characterA);

        upperRow.removeCharacterCard(characterA);

        assertEquals(0, upperRow.getCharacterCount());
        assertTrue(upperRow.getCharacterRow().isEmpty());
    }

    /**
     * Verifies that adding an event places it in the regular event row.
     */
    @Test
    @DisplayName("addEventCard_WhenCalled_AddsEventToEventRow")
    void addEventCard_WhenCalled_AddsEventToEventRow() {
        upperRow.addEventCard(eventA);

        assertEquals(List.of(eventA), upperRow.getEventRow());
    }

    /**
     * Verifies that adding a sustenance event places it in the sustenance row.
     */
    @Test
    @DisplayName("addSustenanceCard_WhenCalled_AddsEventToSustenanceRow")
    void addSustenanceCard_WhenCalled_AddsEventToSustenanceRow() {
        upperRow.addSustenanceCard(eventA);

        assertEquals(List.of(eventA), upperRow.getSustenanceRow());
    }

    /**
     * Verifies that building cards can be added through addBuildings.
     */
    @Test
    @DisplayName("addBuildings_WhenCalled_AddsAllBuildingsToRow")
    void addBuildings_WhenCalled_AddsAllBuildingsToRow() {
        ArrayList<BuildingInterface> buildings =
                new ArrayList<>(List.of(buildingA, buildingB));

        upperRow.addBuildings(buildings);

        assertEquals(List.of(buildingA, buildingB), upperRow.getBuildingRow());
    }

    /**
     * Verifies that removing a building removes it from the row.
     */
    @Test
    @DisplayName("removeBuildingCard_WhenBuildingExists_RemovesBuildingFromRow")
    void removeBuildingCard_WhenBuildingExists_RemovesBuildingFromRow() {
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        upperRow.removeBuildingCard(buildingA);

        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that character ids are returned in row order.
     */
    @Test
    @DisplayName("getCharacterCards_WhenCharactersExist_ReturnsTheirIds")
    void getCharacterCards_WhenCharactersExist_ReturnsTheirIds() {
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        when(characterB.getId()).thenReturn(CHARACTER_B_ID);

        upperRow.addCharacterCard(characterA);
        upperRow.addCharacterCard(characterB);

        assertEquals(
                List.of(CHARACTER_A_ID, CHARACTER_B_ID),
                upperRow.getCharacterCards()
        );
    }

    /**
     * Verifies that building ids are returned in row order.
     */
    @Test
    @DisplayName("getBuildingCardIds_WhenBuildingsExist_ReturnsTheirIds")
    void getBuildingCardIds_WhenBuildingsExist_ReturnsTheirIds() {
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        when(buildingB.getId()).thenReturn(BUILDING_B_ID);

        upperRow.addBuildings(new ArrayList<>(List.of(buildingA, buildingB)));

        assertEquals(
                List.of(BUILDING_A_ID, BUILDING_B_ID),
                upperRow.getBuildingCardIds()
        );
    }

    /**
     * Verifies that regular event ids are returned in row order.
     */
    @Test
    @DisplayName("getEventCardIds_WhenEventsExist_ReturnsTheirIds")
    void getEventCardIds_WhenEventsExist_ReturnsTheirIds() {
        when(eventA.getId()).thenReturn(EVENT_A_ID);
        when(eventB.getId()).thenReturn(EVENT_B_ID);

        upperRow.addEventCard(eventA);
        upperRow.addEventCard(eventB);

        assertEquals(
                List.of(EVENT_A_ID, EVENT_B_ID),
                upperRow.getEventCardIds()
        );
    }

    /**
     * Verifies that sustenance event ids are returned in row order.
     */
    @Test
    @DisplayName("getSustenanceCardIds_WhenSustenancesExist_ReturnsTheirIds")
    void getSustenanceCardIds_WhenSustenancesExist_ReturnsTheirIds() {
        when(eventA.getId()).thenReturn(EVENT_A_ID);
        when(eventB.getId()).thenReturn(EVENT_B_ID);

        upperRow.addSustenanceCard(eventA);
        upperRow.addSustenanceCard(eventB);

        assertEquals(
                List.of(EVENT_A_ID, EVENT_B_ID),
                upperRow.getSustenanceCardIds()
        );
    }

    /**
     * Verifies that a character can be retrieved by its id.
     */
    @Test
    @DisplayName("getCardById_WhenCharacterIdExists_ReturnsCharacter")
    void getCardById_WhenCharacterIdExists_ReturnsCharacter() {
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        upperRow.addCharacterCard(characterA);

        Pickable result = upperRow.getCardById(CHARACTER_A_ID);

        assertSame(characterA, result);
    }

    /**
     * Verifies that a building can be retrieved by its id.
     */
    @Test
    @DisplayName("getCardById_WhenBuildingIdExists_ReturnsBuilding")
    void getCardById_WhenBuildingIdExists_ReturnsBuilding() {
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        Pickable result = upperRow.getCardById(BUILDING_A_ID);

        assertSame(buildingA, result);
    }

    /**
     * Verifies that requesting a non-existing card id throws an exception.
     */
    @Test
    @DisplayName("getCardById_WhenCardDoesNotExist_ThrowsRuntimeException")
    void getCardById_WhenCardDoesNotExist_ThrowsRuntimeException() {
        assertThrows(
                RuntimeException.class,
                () -> upperRow.getCardById(CHARACTER_A_ID)
        );
    }

    /**
     * Verifies that containsCard returns true for an existing character.
     */
    @Test
    @DisplayName("containsCard_WhenCharacterExists_ReturnsTrue")
    void containsCard_WhenCharacterExists_ReturnsTrue() {
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        upperRow.addCharacterCard(characterA);

        assertTrue(upperRow.containsCard(CHARACTER_A_ID));
    }

    /**
     * Verifies that containsCard returns true for an existing building.
     */
    @Test
    @DisplayName("containsCard_WhenBuildingExists_ReturnsTrue")
    void containsCard_WhenBuildingExists_ReturnsTrue() {
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        assertTrue(upperRow.containsCard(BUILDING_A_ID));
    }

    /**
     * Verifies that containsCard returns false when no card has the requested id.
     */
    @Test
    @DisplayName("containsCard_WhenCardDoesNotExist_ReturnsFalse")
    void containsCard_WhenCardDoesNotExist_ReturnsFalse() {
        assertFalse(upperRow.containsCard(CHARACTER_A_ID));
    }

    /**
     * Verifies that character-row getters return defensive copies.
     */
    @Test
    @DisplayName("getCharacterRow_WhenReturnedListIsModified_DoesNotModifyInternalRow")
    void getCharacterRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        upperRow.addCharacterCard(characterA);

        ArrayList<CharacterInterface> returnedCharacters =
                upperRow.getCharacterRow();
        returnedCharacters.clear();

        assertEquals(1, upperRow.getCharacterCount());
    }

    /**
     * Verifies that event-row getters return defensive copies.
     */
    @Test
    @DisplayName("getEventRow_WhenReturnedListIsModified_DoesNotModifyInternalRow")
    void getEventRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        upperRow.addEventCard(eventA);

        ArrayList<EventInterface> returnedEvents = upperRow.getEventRow();
        returnedEvents.clear();

        assertEquals(1, upperRow.getEventRow().size());
    }

    /**
     * Verifies that sustenance-row getters return defensive copies.
     */
    @Test
    @DisplayName("getSustenanceRow_WhenReturnedListIsModified_DoesNotModifyInternalRow")
    void getSustenanceRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        upperRow.addSustenanceCard(eventA);

        ArrayList<EventInterface> returnedSustenances =
                upperRow.getSustenanceRow();
        returnedSustenances.clear();

        assertEquals(1, upperRow.getSustenanceRow().size());
    }

    /**
     * Verifies that building-row getters return defensive copies.
     */
    @Test
    @DisplayName("getBuildingRow_WhenReturnedListIsModified_DoesNotModifyInternalRow")
    void getBuildingRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        ArrayList<BuildingInterface> returnedBuildings =
                upperRow.getBuildingRow();
        returnedBuildings.clear();

        assertEquals(1, upperRow.getBuildingRow().size());
    }

    /**
     * Verifies that an upper row correctly shifts tribe cards to a lower row.
     */
    @Test
    @DisplayName("shiftRow_WhenCalledFromUpperToLower_MovesAndClearsTribeCards")
    void shiftRow_WhenCalledFromUpperToLower_MovesAndClearsTribeCards() {
        upperRow.addCharacterCard(characterA);
        upperRow.addEventCard(eventA);
        upperRow.addSustenanceCard(eventB);

        upperRow.shiftRow(lowerRow);

        assertEquals(List.of(characterA), lowerRow.getCharacterRow());
        assertTrue(upperRow.getCharacterRow().isEmpty());
        assertTrue(upperRow.getEventRow().isEmpty());
        assertTrue(upperRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that shiftRow is rejected when invoked on a lower row.
     */
    @Test
    @DisplayName("shiftRow_WhenCalledOnLowerRow_ThrowsIllegalArgumentException")
    void shiftRow_WhenCalledOnLowerRow_ThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> lowerRow.shiftRow(lowerRow)
        );
    }

    /**
     * Verifies that shiftRow is rejected when the destination row is upper.
     */
    @Test
    @DisplayName("shiftRow_WhenDestinationIsUpperRow_ThrowsIllegalArgumentException")
    void shiftRow_WhenDestinationIsUpperRow_ThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> upperRow.shiftRow(upperRow)
        );
    }

    /**
     * Verifies that clearing lower tribe cards removes characters, events,
     * and sustenance cards.
     */
    @Test
    @DisplayName("clearLowerRowTribeCards_WhenCalledOnLowerRow_ClearsAllTribeCards")
    void clearLowerRowTribeCards_WhenCalledOnLowerRow_ClearsAllTribeCards() {
        lowerRow.addCharacterCard(characterA);
        lowerRow.addEventCard(eventA);
        lowerRow.addSustenanceCard(eventB);

        lowerRow.clearLowerRowTribeCards();

        assertTrue(lowerRow.getCharacterRow().isEmpty());
        assertTrue(lowerRow.getEventRow().isEmpty());
        assertTrue(lowerRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that clearing lower tribe cards from an upper row is rejected.
     */
    @Test
    @DisplayName("clearLowerRowTribeCards_WhenCalledOnUpperRow_ThrowsIllegalStateException")
    void clearLowerRowTribeCards_WhenCalledOnUpperRow_ThrowsIllegalStateException() {
        assertThrows(
                IllegalStateException.class,
                () -> upperRow.clearLowerRowTribeCards()
        );
    }

    /**
     * Verifies that refill delegates every drawn tribe card to addToRow.
     */
    @Test
    @DisplayName("refill_WhenCardsAreDrawn_AddsEachCardToThisRow")
    void refill_WhenCardsAreDrawn_AddsEachCardToThisRow() {
        ArrayList<TribeCardInterface> drawnCards =
                new ArrayList<>(List.of(tribeCardA, tribeCardB));

        upperRow.refill(drawnCards);

        verify(tribeCardA).addToRow(upperRow);
        verify(tribeCardB).addToRow(upperRow);
    }

    /**
     * Verifies that an upper row shifts all buildings to a lower row.
     */
    @Test
    @DisplayName("shiftBuildings_WhenCalledFromUpperToLower_MovesAndClearsBuildings")
    void shiftBuildings_WhenCalledFromUpperToLower_MovesAndClearsBuildings() {
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA, buildingB)));

        upperRow.shiftBuildings(lowerRow);

        assertEquals(
                List.of(buildingA, buildingB),
                lowerRow.getBuildingRow()
        );
        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that shifting buildings from a lower row is rejected.
     */
    @Test
    @DisplayName("shiftBuildings_WhenCalledOnLowerRow_ThrowsIllegalArgumentException")
    void shiftBuildings_WhenCalledOnLowerRow_ThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> lowerRow.shiftBuildings(lowerRow)
        );
    }

    /**
     * Verifies that refilling buildings adds all supplied buildings to an upper row.
     */
    @Test
    @DisplayName("refillBuildings_WhenCalledOnUpperRow_AddsAllBuildings")
    void refillBuildings_WhenCalledOnUpperRow_AddsAllBuildings() {
        ArrayList<BuildingInterface> buildings =
                new ArrayList<>(List.of(buildingA, buildingB));

        upperRow.refillBuildings(buildings);

        assertEquals(buildings, upperRow.getBuildingRow());
    }

    /**
     * Verifies that refilling buildings on a lower row is rejected.
     */
    @Test
    @DisplayName("refillBuildings_WhenCalledOnLowerRow_ThrowsIllegalStateException")
    void refillBuildings_WhenCalledOnLowerRow_ThrowsIllegalStateException() {
        assertThrows(
                IllegalStateException.class,
                () -> lowerRow.refillBuildings(new ArrayList<>())
        );
    }

    /**
     * Verifies that isEmpty is true only when both character and building rows are empty.
     */
    @Test
    @DisplayName("isEmpty_WhenNoCharactersOrBuildings_ReturnsTrue")
    void isEmpty_WhenNoCharactersOrBuildings_ReturnsTrue() {
        assertTrue(upperRow.isEmpty());
    }

    /**
     * Verifies that isEmpty returns false when a character exists.
     */
    @Test
    @DisplayName("isEmpty_WhenCharacterExists_ReturnsFalse")
    void isEmpty_WhenCharacterExists_ReturnsFalse() {
        upperRow.addCharacterCard(characterA);

        assertFalse(upperRow.isEmpty());
    }

    /**
     * Verifies that isEmpty returns false when a building exists.
     */
    @Test
    @DisplayName("isEmpty_WhenBuildingExists_ReturnsFalse")
    void isEmpty_WhenBuildingExists_ReturnsFalse() {
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        assertFalse(upperRow.isEmpty());
    }

    /**
     * Verifies that lower-row buildings can be cleared.
     */
    @Test
    @DisplayName("clearLowerRowBuildings_WhenCalled_ClearsBuildings")
    void clearLowerRowBuildings_WhenCalled_ClearsBuildings() {
        lowerRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        lowerRow.clearLowerRowBuildings();

        assertTrue(lowerRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that sustenance cards can be cleared independently.
     */
    @Test
    @DisplayName("clearSustenances_WhenCalled_ClearsSustenanceRow")
    void clearSustenances_WhenCalled_ClearsSustenanceRow() {
        lowerRow.addSustenanceCard(eventA);

        lowerRow.clearSustenances();

        assertTrue(lowerRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that regular events can be cleared independently.
     */
    @Test
    @DisplayName("clearEvents_WhenCalled_ClearsEventRow")
    void clearEvents_WhenCalled_ClearsEventRow() {
        lowerRow.addEventCard(eventA);

        lowerRow.clearEvents();

        assertTrue(lowerRow.getEventRow().isEmpty());
    }

    /**
     * Verifies that addEvents delegates each event to its addToRow method.
     */
    @Test
    @DisplayName("addEvents_WhenCalled_DelegatesEveryEventToThisRow")
    void addEvents_WhenCalled_DelegatesEveryEventToThisRow() {
        ArrayList<EventInterface> events =
                new ArrayList<>(List.of(eventA, eventB));

        lowerRow.addEvents(events);

        verify(eventA).addToRow(lowerRow);
        verify(eventB).addToRow(lowerRow);
    }
}