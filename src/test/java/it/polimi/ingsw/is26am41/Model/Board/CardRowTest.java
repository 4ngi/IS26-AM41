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
 * Test suite for {@link CardRow}.
 *
 * <p>Verifies the row's responsibilities as the container of tribe cards
 * (characters, events, sustenance events, buildings): correct initialization,
 * add/remove behavior, id-based lookup, defensive copying of exposed lists,
 * and the upper-to-lower shifting/refilling mechanics used by the board.</p>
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
     * Verifies that a newly created {@link CardRow} marked as upper is correctly
     * flagged as such and starts with every internal collection empty.
     *
     * <p>Component under test: {@code CardRow} constructor — upper row initialization.</p>
     */
    @Test
    @DisplayName("constructor — upper row is flagged as upper and starts empty")
    void constructor_WhenUpperRowCreated_InitializesEmptyUpperRow() {
        // Arrange & Act
        // (row created in setUp())

        // Assert
        assertTrue(upperRow.isUpperRow());
        assertEquals(0, upperRow.getCharacterCount());
        assertTrue(upperRow.getCharacterRow().isEmpty());
        assertTrue(upperRow.getEventRow().isEmpty());
        assertTrue(upperRow.getSustenanceRow().isEmpty());
        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that a newly created {@link CardRow} marked as lower is correctly
     * flagged as such by {@link CardRow#isUpperRow()}.
     *
     * <p>Component under test: {@code CardRow} constructor — lower row initialization.</p>
     */
    @Test
    @DisplayName("constructor — lower row is flagged as lower")
    void constructor_WhenLowerRowCreated_InitializesLowerRow() {
        // Arrange & Act
        // (row created in setUp())

        // Assert
        assertFalse(lowerRow.isUpperRow());
    }

    /**
     * Verifies that {@link CardRow#addCharacterCard(CharacterInterface)} appends
     * the given character to the character row and increments the character count.
     *
     * <p>Component under test: {@code CardRow} — character addition.</p>
     */
    @Test
    @DisplayName("addCharacterCard — adds the character to the row and updates the count")
    void addCharacterCard_WhenCalled_AddsCharacterToRow() {
        // Arrange
        // (characterA mock provided by Mockito)

        // Act
        upperRow.addCharacterCard(characterA);

        // Assert
        assertEquals(1, upperRow.getCharacterCount());
        assertEquals(List.of(characterA), upperRow.getCharacterRow());
    }

    /**
     * Verifies that {@link CardRow#removeCharacterCard(CharacterInterface)} removes
     * a previously added character from the row and decrements the character count.
     *
     * <p>Component under test: {@code CardRow} — character removal.</p>
     */
    @Test
    @DisplayName("removeCharacterCard — removes an existing character from the row")
    void removeCharacterCard_WhenCharacterExists_RemovesCharacterFromRow() {
        // Arrange
        upperRow.addCharacterCard(characterA);

        // Act
        upperRow.removeCharacterCard(characterA);

        // Assert
        assertEquals(0, upperRow.getCharacterCount());
        assertTrue(upperRow.getCharacterRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#addEventCard(EventInterface)} places the event
     * in the regular event row (as opposed to the sustenance row).
     *
     * <p>Component under test: {@code CardRow} — regular event addition.</p>
     */
    @Test
    @DisplayName("addEventCard — adds the event to the regular event row")
    void addEventCard_WhenCalled_AddsEventToEventRow() {
        // Arrange
        // (eventA mock provided by Mockito)

        // Act
        upperRow.addEventCard(eventA);

        // Assert
        assertEquals(List.of(eventA), upperRow.getEventRow());
    }

    /**
     * Verifies that {@link CardRow#addSustenanceCard(EventInterface)} places the
     * event in the sustenance row (as opposed to the regular event row).
     *
     * <p>Component under test: {@code CardRow} — sustenance event addition.</p>
     */
    @Test
    @DisplayName("addSustenanceCard — adds the event to the sustenance row")
    void addSustenanceCard_WhenCalled_AddsEventToSustenanceRow() {
        // Arrange
        // (eventA mock provided by Mockito)

        // Act
        upperRow.addSustenanceCard(eventA);

        // Assert
        assertEquals(List.of(eventA), upperRow.getSustenanceRow());
    }

    /**
     * Verifies that {@link CardRow#addBuildings(ArrayList)} appends every supplied
     * building to the building row, preserving insertion order.
     *
     * <p>Component under test: {@code CardRow} — bulk building addition.</p>
     */
    @Test
    @DisplayName("addBuildings — adds all supplied buildings to the building row")
    void addBuildings_WhenCalled_AddsAllBuildingsToRow() {
        // Arrange
        ArrayList<BuildingInterface> buildings =
                new ArrayList<>(List.of(buildingA, buildingB));

        // Act
        upperRow.addBuildings(buildings);

        // Assert
        assertEquals(List.of(buildingA, buildingB), upperRow.getBuildingRow());
    }

    /**
     * Verifies that {@link CardRow#removeBuildingCard(BuildingInterface)} removes
     * a previously added building from the building row.
     *
     * <p>Component under test: {@code CardRow} — building removal.</p>
     */
    @Test
    @DisplayName("removeBuildingCard — removes an existing building from the row")
    void removeBuildingCard_WhenBuildingExists_RemovesBuildingFromRow() {
        // Arrange
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        upperRow.removeBuildingCard(buildingA);

        // Assert
        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#getCharacterCards()} returns the ids of the
     * characters currently in the row, in row order.
     *
     * <p>Component under test: {@code CardRow} — character id projection.</p>
     */
    @Test
    @DisplayName("getCharacterCards — returns character ids in row order")
    void getCharacterCards_WhenCharactersExist_ReturnsTheirIds() {
        // Arrange
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        when(characterB.getId()).thenReturn(CHARACTER_B_ID);
        upperRow.addCharacterCard(characterA);
        upperRow.addCharacterCard(characterB);

        // Act
        List<Integer> result = upperRow.getCharacterCards();

        // Assert
        assertEquals(List.of(CHARACTER_A_ID, CHARACTER_B_ID), result);
    }

    /**
     * Verifies that {@link CardRow#getBuildingCardIds()} returns the ids of the
     * buildings currently in the row, in row order.
     *
     * <p>Component under test: {@code CardRow} — building id projection.</p>
     */
    @Test
    @DisplayName("getBuildingCardIds — returns building ids in row order")
    void getBuildingCardIds_WhenBuildingsExist_ReturnsTheirIds() {
        // Arrange
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        when(buildingB.getId()).thenReturn(BUILDING_B_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA, buildingB)));

        // Act
        List<Integer> result = upperRow.getBuildingCardIds();

        // Assert
        assertEquals(List.of(BUILDING_A_ID, BUILDING_B_ID), result);
    }

    /**
     * Verifies that {@link CardRow#getEventCardIds()} returns the ids of the
     * regular events currently in the row, in row order.
     *
     * <p>Component under test: {@code CardRow} — regular event id projection.</p>
     */
    @Test
    @DisplayName("getEventCardIds — returns regular event ids in row order")
    void getEventCardIds_WhenEventsExist_ReturnsTheirIds() {
        // Arrange
        when(eventA.getId()).thenReturn(EVENT_A_ID);
        when(eventB.getId()).thenReturn(EVENT_B_ID);
        upperRow.addEventCard(eventA);
        upperRow.addEventCard(eventB);

        // Act
        List<Integer> result = upperRow.getEventCardIds();

        // Assert
        assertEquals(List.of(EVENT_A_ID, EVENT_B_ID), result);
    }

    /**
     * Verifies that {@link CardRow#getSustenanceCardIds()} returns the ids of the
     * sustenance events currently in the row, in row order.
     *
     * <p>Component under test: {@code CardRow} — sustenance event id projection.</p>
     */
    @Test
    @DisplayName("getSustenanceCardIds — returns sustenance event ids in row order")
    void getSustenanceCardIds_WhenSustenancesExist_ReturnsTheirIds() {
        // Arrange
        when(eventA.getId()).thenReturn(EVENT_A_ID);
        when(eventB.getId()).thenReturn(EVENT_B_ID);
        upperRow.addSustenanceCard(eventA);
        upperRow.addSustenanceCard(eventB);

        // Act
        List<Integer> result = upperRow.getSustenanceCardIds();

        // Assert
        assertEquals(List.of(EVENT_A_ID, EVENT_B_ID), result);
    }

    /**
     * Verifies that {@link CardRow#getCardById(int)} returns the matching
     * {@link CharacterInterface} instance when the id belongs to a character.
     *
     * <p>Component under test: {@code CardRow} — id-based lookup across character cards.</p>
     */
    @Test
    @DisplayName("getCardById — returns the matching character when the id exists")
    void getCardById_WhenCharacterIdExists_ReturnsCharacter() {
        // Arrange
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        upperRow.addCharacterCard(characterA);

        // Act
        Pickable result = upperRow.getCardById(CHARACTER_A_ID);

        // Assert
        assertSame(characterA, result);
    }

    /**
     * Verifies that {@link CardRow#getCardById(int)} returns the matching
     * {@link BuildingInterface} instance when the id belongs to a building.
     *
     * <p>Component under test: {@code CardRow} — id-based lookup across building cards.</p>
     */
    @Test
    @DisplayName("getCardById — returns the matching building when the id exists")
    void getCardById_WhenBuildingIdExists_ReturnsBuilding() {
        // Arrange
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        Pickable result = upperRow.getCardById(BUILDING_A_ID);

        // Assert
        assertSame(buildingA, result);
    }

    /**
     * Verifies that {@link CardRow#getCardById(int)} throws a {@link RuntimeException}
     * when no card in the row matches the requested id.
     *
     * <p>Component under test: {@code CardRow} — id-based lookup failure handling.</p>
     */
    @Test
    @DisplayName("getCardById — throws RuntimeException when no card matches the id")
    void getCardById_WhenCardDoesNotExist_ThrowsRuntimeException() {
        // Arrange
        // (upperRow is empty, as created in setUp())

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> upperRow.getCardById(CHARACTER_A_ID)
        );
    }

    /**
     * Verifies that {@link CardRow#containsCard(int)} returns {@code true} when
     * the requested id matches an existing character.
     *
     * <p>Component under test: {@code CardRow} — card presence check for characters.</p>
     */
    @Test
    @DisplayName("containsCard — returns true when the id matches an existing character")
    void containsCard_WhenCharacterExists_ReturnsTrue() {
        // Arrange
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        upperRow.addCharacterCard(characterA);

        // Act
        boolean result = upperRow.containsCard(CHARACTER_A_ID);

        // Assert
        assertTrue(result);
    }

    /**
     * Verifies that {@link CardRow#containsCard(int)} returns {@code true} when
     * the requested id matches an existing building.
     *
     * <p>Component under test: {@code CardRow} — card presence check for buildings.</p>
     */
    @Test
    @DisplayName("containsCard — returns true when the id matches an existing building")
    void containsCard_WhenBuildingExists_ReturnsTrue() {
        // Arrange
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        boolean result = upperRow.containsCard(BUILDING_A_ID);

        // Assert
        assertTrue(result);
    }

    /**
     * Verifies that {@link CardRow#containsCard(int)} returns {@code false} when
     * no card in the row matches the requested id.
     *
     * <p>Component under test: {@code CardRow} — card presence check on a row without matches.</p>
     */
    @Test
    @DisplayName("containsCard — returns false when no card matches the id")
    void containsCard_WhenCardDoesNotExist_ReturnsFalse() {
        // Arrange
        // (upperRow is empty, as created in setUp())

        // Act
        boolean result = upperRow.containsCard(CHARACTER_A_ID);

        // Assert
        assertFalse(result);
    }

    /**
     * Verifies that {@link CardRow#containsCard(int)} skips non-matching
     * characters before finding the matching one, exercising both the
     * negative and positive branches of the character-matching condition
     * within a single invocation.
     *
     * <p>Component under test: {@code CardRow} — card presence check with a
     * non-matching character preceding the matching one.</p>
     */
    @Test
    @DisplayName("containsCard — returns true when a non-matching character precedes the matching one")
    void containsCard_WhenNonMatchingCharacterPrecedesMatch_ReturnsTrue() {
        // Arrange
        when(characterA.getId()).thenReturn(CHARACTER_A_ID);
        when(characterB.getId()).thenReturn(CHARACTER_B_ID);
        upperRow.addCharacterCard(characterA);
        upperRow.addCharacterCard(characterB);

        // Act
        boolean result = upperRow.containsCard(CHARACTER_B_ID);

        // Assert
        assertTrue(result);
    }

    /**
     * Verifies that {@link CardRow#containsCard(int)} skips non-matching
     * buildings before finding the matching one, exercising both the
     * negative and positive branches of the building-matching condition
     * within a single invocation.
     *
     * <p>Component under test: {@code CardRow} — card presence check with a
     * non-matching building preceding the matching one.</p>
     */
    @Test
    @DisplayName("containsCard — returns true when a non-matching building precedes the matching one")
    void containsCard_WhenNonMatchingBuildingPrecedesMatch_ReturnsTrue() {
        // Arrange
        when(buildingA.getId()).thenReturn(BUILDING_A_ID);
        when(buildingB.getId()).thenReturn(BUILDING_B_ID);
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA, buildingB)));

        // Act
        boolean result = upperRow.containsCard(BUILDING_B_ID);

        // Assert
        assertTrue(result);
    }

    /**
     * Verifies that the list returned by {@link CardRow#getCharacterRow()} is a
     * defensive copy: clearing it does not affect the row's internal state.
     *
     * <p>Component under test: {@code CardRow} — defensive copying of the character row.</p>
     */
    @Test
    @DisplayName("getCharacterRow — returned list is a defensive copy of the internal row")
    void getCharacterRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        // Arrange
        upperRow.addCharacterCard(characterA);

        // Act
        ArrayList<CharacterInterface> returnedCharacters =
                upperRow.getCharacterRow();
        returnedCharacters.clear();

        // Assert
        assertEquals(1, upperRow.getCharacterCount());
    }

    /**
     * Verifies that the list returned by {@link CardRow#getEventRow()} is a
     * defensive copy: clearing it does not affect the row's internal state.
     *
     * <p>Component under test: {@code CardRow} — defensive copying of the event row.</p>
     */
    @Test
    @DisplayName("getEventRow — returned list is a defensive copy of the internal row")
    void getEventRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        // Arrange
        upperRow.addEventCard(eventA);

        // Act
        ArrayList<EventInterface> returnedEvents = upperRow.getEventRow();
        returnedEvents.clear();

        // Assert
        assertEquals(1, upperRow.getEventRow().size());
    }

    /**
     * Verifies that the list returned by {@link CardRow#getSustenanceRow()} is a
     * defensive copy: clearing it does not affect the row's internal state.
     *
     * <p>Component under test: {@code CardRow} — defensive copying of the sustenance row.</p>
     */
    @Test
    @DisplayName("getSustenanceRow — returned list is a defensive copy of the internal row")
    void getSustenanceRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        // Arrange
        upperRow.addSustenanceCard(eventA);

        // Act
        ArrayList<EventInterface> returnedSustenances =
                upperRow.getSustenanceRow();
        returnedSustenances.clear();

        // Assert
        assertEquals(1, upperRow.getSustenanceRow().size());
    }

    /**
     * Verifies that the list returned by {@link CardRow#getBuildingRow()} is a
     * defensive copy: clearing it does not affect the row's internal state.
     *
     * <p>Component under test: {@code CardRow} — defensive copying of the building row.</p>
     */
    @Test
    @DisplayName("getBuildingRow — returned list is a defensive copy of the internal row")
    void getBuildingRow_WhenReturnedListIsModified_DoesNotModifyInternalRow() {
        // Arrange
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        ArrayList<BuildingInterface> returnedBuildings =
                upperRow.getBuildingRow();
        returnedBuildings.clear();

        // Assert
        assertEquals(1, upperRow.getBuildingRow().size());
    }

    /**
     * Verifies that {@link CardRow#shiftRow(CardRowInterface)} moves characters, events,
     * and sustenance cards from an upper row to a lower row, leaving the upper
     * row's tribe-card collections empty.
     *
     * <p>Component under test: {@code CardRow} — upper-to-lower tribe card shifting.</p>
     */
    @Test
    @DisplayName("shiftRow — moves tribe cards from the upper row to the lower row and clears the upper row")
    void shiftRow_WhenCalledFromUpperToLower_MovesAndClearsTribeCards() {
        // Arrange
        upperRow.addCharacterCard(characterA);
        upperRow.addEventCard(eventA);
        upperRow.addSustenanceCard(eventB);

        // Act
        upperRow.shiftRow(lowerRow);

        // Assert
        assertEquals(List.of(characterA), lowerRow.getCharacterRow());
        assertTrue(upperRow.getCharacterRow().isEmpty());
        assertTrue(upperRow.getEventRow().isEmpty());
        assertTrue(upperRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#shiftRow(CardRowInterface)} throws an
     * {@link IllegalArgumentException} when invoked on a row that is not upper.
     *
     * <p>Component under test: {@code CardRow} — shiftRow source-row validation.</p>
     */
    @Test
    @DisplayName("shiftRow — throws IllegalArgumentException when invoked on a lower row")
    void shiftRow_WhenCalledOnLowerRow_ThrowsIllegalArgumentException() {
        // Arrange & Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> lowerRow.shiftRow(lowerRow)
        );
    }

    /**
     * Verifies that {@link CardRow#shiftRow(CardRowInterface)} throws an
     * {@link IllegalArgumentException} when the destination row is itself upper.
     *
     * <p>Component under test: {@code CardRow} — shiftRow destination-row validation.</p>
     */
    @Test
    @DisplayName("shiftRow — throws IllegalArgumentException when the destination row is upper")
    void shiftRow_WhenDestinationIsUpperRow_ThrowsIllegalArgumentException() {
        // Arrange & Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> upperRow.shiftRow(upperRow)
        );
    }

    /**
     * Verifies that {@link CardRow#clearLowerRowTribeCards()} empties the
     * character, event, and sustenance rows of a lower row.
     *
     * <p>Component under test: {@code CardRow} — lower-row tribe card clearing.</p>
     */
    @Test
    @DisplayName("clearLowerRowTribeCards — clears characters, events, and sustenance cards on a lower row")
    void clearLowerRowTribeCards_WhenCalledOnLowerRow_ClearsAllTribeCards() {
        // Arrange
        lowerRow.addCharacterCard(characterA);
        lowerRow.addEventCard(eventA);
        lowerRow.addSustenanceCard(eventB);

        // Act
        lowerRow.clearLowerRowTribeCards();

        // Assert
        assertTrue(lowerRow.getCharacterRow().isEmpty());
        assertTrue(lowerRow.getEventRow().isEmpty());
        assertTrue(lowerRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#clearLowerRowTribeCards()} throws an
     * {@link IllegalStateException} when invoked on an upper row.
     *
     * <p>Component under test: {@code CardRow} — clearLowerRowTribeCards row-type validation.</p>
     */
    @Test
    @DisplayName("clearLowerRowTribeCards — throws IllegalStateException when invoked on an upper row")
    void clearLowerRowTribeCards_WhenCalledOnUpperRow_ThrowsIllegalStateException() {
        // Arrange & Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> upperRow.clearLowerRowTribeCards()
        );
    }

    /**
     * Verifies that {@link CardRow#refill(ArrayList)} delegates each drawn
     * {@link TribeCardInterface} to its own {@code addToRow} method, passing
     * this row as the destination.
     *
     * <p>Component under test: {@code CardRow} — tribe card refilling delegation.</p>
     */
    @Test
    @DisplayName("refill — delegates every drawn tribe card to its own addToRow method")
    void refill_WhenCardsAreDrawn_AddsEachCardToThisRow() {
        // Arrange
        ArrayList<TribeCardInterface> drawnCards =
                new ArrayList<>(List.of(tribeCardA, tribeCardB));

        // Act
        upperRow.refill(drawnCards);

        // Assert
        verify(tribeCardA).addToRow(upperRow);
        verify(tribeCardB).addToRow(upperRow);
    }

    /**
     * Verifies that {@link CardRow#shiftBuildings(CardRowInterface)} moves all buildings
     * from an upper row to a lower row, leaving the upper row's building list empty.
     *
     * <p>Component under test: {@code CardRow} — upper-to-lower building shifting.</p>
     */
    @Test
    @DisplayName("shiftBuildings — moves buildings from the upper row to the lower row and clears the upper row")
    void shiftBuildings_WhenCalledFromUpperToLower_MovesAndClearsBuildings() {
        // Arrange
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA, buildingB)));

        // Act
        upperRow.shiftBuildings(lowerRow);

        // Assert
        assertEquals(
                List.of(buildingA, buildingB),
                lowerRow.getBuildingRow()
        );
        assertTrue(upperRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#shiftBuildings(CardRowInterface)} throws an
     * {@link IllegalArgumentException} when invoked on a row that is not upper.
     *
     * <p>Component under test: {@code CardRow} — shiftBuildings source-row validation.</p>
     */
    @Test
    @DisplayName("shiftBuildings — throws IllegalArgumentException when invoked on a lower row")
    void shiftBuildings_WhenCalledOnLowerRow_ThrowsIllegalArgumentException() {
        // Arrange & Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> lowerRow.shiftBuildings(lowerRow)
        );
    }

    /**
     * Verifies that {@link CardRow#refillBuildings(ArrayList)} adds all supplied
     * buildings to an upper row's building row.
     *
     * <p>Component under test: {@code CardRow} — upper-row building refilling.</p>
     */
    @Test
    @DisplayName("refillBuildings — adds all supplied buildings when invoked on an upper row")
    void refillBuildings_WhenCalledOnUpperRow_AddsAllBuildings() {
        // Arrange
        ArrayList<BuildingInterface> buildings =
                new ArrayList<>(List.of(buildingA, buildingB));

        // Act
        upperRow.refillBuildings(buildings);

        // Assert
        assertEquals(buildings, upperRow.getBuildingRow());
    }

    /**
     * Verifies that {@link CardRow#refillBuildings(ArrayList)} throws an
     * {@link IllegalStateException} when invoked on a lower row.
     *
     * <p>Component under test: {@code CardRow} — refillBuildings row-type validation.</p>
     */
    @Test
    @DisplayName("refillBuildings — throws IllegalStateException when invoked on a lower row")
    void refillBuildings_WhenCalledOnLowerRow_ThrowsIllegalStateException() {
        // Arrange & Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> lowerRow.refillBuildings(new ArrayList<>())
        );
    }

    /**
     * Verifies that {@link CardRow#isEmpty()} returns {@code true} when both
     * the character row and the building row are empty.
     *
     * <p>Component under test: {@code CardRow} — emptiness check on a fully empty row.</p>
     */
    @Test
    @DisplayName("isEmpty — returns true when neither characters nor buildings are present")
    void isEmpty_WhenNoCharactersOrBuildings_ReturnsTrue() {
        // Arrange
        // (upperRow is empty, as created in setUp())

        // Act
        boolean result = upperRow.isEmpty();

        // Assert
        assertTrue(result);
    }

    /**
     * Verifies that {@link CardRow#isEmpty()} returns {@code false} when the
     * character row contains at least one character.
     *
     * <p>Component under test: {@code CardRow} — emptiness check with a character present.</p>
     */
    @Test
    @DisplayName("isEmpty — returns false when a character is present")
    void isEmpty_WhenCharacterExists_ReturnsFalse() {
        // Arrange
        upperRow.addCharacterCard(characterA);

        // Act
        boolean result = upperRow.isEmpty();

        // Assert
        assertFalse(result);
    }

    /**
     * Verifies that {@link CardRow#isEmpty()} returns {@code false} when the
     * building row contains at least one building.
     *
     * <p>Component under test: {@code CardRow} — emptiness check with a building present.</p>
     */
    @Test
    @DisplayName("isEmpty — returns false when a building is present")
    void isEmpty_WhenBuildingExists_ReturnsFalse() {
        // Arrange
        upperRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        boolean result = upperRow.isEmpty();

        // Assert
        assertFalse(result);
    }

    /**
     * Verifies that {@link CardRow#clearLowerRowBuildings()} empties the
     * building row of a lower row.
     *
     * <p>Component under test: {@code CardRow} — lower-row building clearing.</p>
     */
    @Test
    @DisplayName("clearLowerRowBuildings — clears the building row of a lower row")
    void clearLowerRowBuildings_WhenCalled_ClearsBuildings() {
        // Arrange
        lowerRow.addBuildings(new ArrayList<>(List.of(buildingA)));

        // Act
        lowerRow.clearLowerRowBuildings();

        // Assert
        assertTrue(lowerRow.getBuildingRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#clearSustenances()} empties the sustenance
     * row without affecting other tribe-card collections.
     *
     * <p>Component under test: {@code CardRow} — independent sustenance row clearing.</p>
     */
    @Test
    @DisplayName("clearSustenances — clears the sustenance row")
    void clearSustenances_WhenCalled_ClearsSustenanceRow() {
        // Arrange
        lowerRow.addSustenanceCard(eventA);

        // Act
        lowerRow.clearSustenances();

        // Assert
        assertTrue(lowerRow.getSustenanceRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#clearEvents()} empties the regular event
     * row without affecting other tribe-card collections.
     *
     * <p>Component under test: {@code CardRow} — independent event row clearing.</p>
     */
    @Test
    @DisplayName("clearEvents — clears the regular event row")
    void clearEvents_WhenCalled_ClearsEventRow() {
        // Arrange
        lowerRow.addEventCard(eventA);

        // Act
        lowerRow.clearEvents();

        // Assert
        assertTrue(lowerRow.getEventRow().isEmpty());
    }

    /**
     * Verifies that {@link CardRow#addEvents(ArrayList)} delegates each event
     * to its own {@code addToRow} method, passing this row as the destination.
     *
     * <p>Component under test: {@code CardRow} — bulk event addition delegation.</p>
     */
    @Test
    @DisplayName("addEvents — delegates every event to its own addToRow method")
    void addEvents_WhenCalled_DelegatesEveryEventToThisRow() {
        // Arrange
        ArrayList<EventInterface> events =
                new ArrayList<>(List.of(eventA, eventB));

        // Act
        lowerRow.addEvents(events);

        // Assert
        verify(eventA).addToRow(lowerRow);
        verify(eventB).addToRow(lowerRow);
    }
}