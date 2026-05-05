package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("CardRow")
class CardRowTest {

    private CharacterInterface character(int id) {
        CharacterInterface character = mock(CharacterInterface.class);
        when(character.getId()).thenReturn(id);

        doAnswer(invocation -> {
            CardRowInterface row = invocation.getArgument(0);
            row.addCharacterCard(character);
            return null;
        }).when(character).addToRow(any(CardRowInterface.class));

        return character;
    }

    private BuildingInterface building(int id) {
        BuildingInterface building = mock(BuildingInterface.class);
        when(building.getId()).thenReturn(id);
        return building;
    }

    private EventInterface event(int id) {
        EventInterface event = mock(EventInterface.class);
        when(event.getId()).thenReturn(id);

        doAnswer(invocation -> {
            CardRowInterface row = invocation.getArgument(0);
            row.addEventCard(event);
            return null;
        }).when(event).addToRow(any(CardRowInterface.class));

        return event;
    }

    private EventInterface sustenance(int id) {
        EventInterface sustenance = mock(EventInterface.class);
        when(sustenance.getId()).thenReturn(id);

        doAnswer(invocation -> {
            CardRowInterface row = invocation.getArgument(0);
            row.addSustenanceCard(sustenance);
            return null;
        }).when(sustenance).addToRow(any(CardRowInterface.class));

        return sustenance;
    }

    @Nested
    @DisplayName("initialization")
    class InitializationTest {

        @Test
        @DisplayName("constructor creates an empty upper row")
        void constructorCreatesEmptyUpperRow() {
            CardRow row = new CardRow(true);

            assertTrue(row.isUpperRow());
            assertEquals(0, row.getCharacterCount());
            assertTrue(row.getCharacterRow().isEmpty());
            assertTrue(row.getBuildingRow().isEmpty());
            assertTrue(row.getEventRow().isEmpty());
            assertTrue(row.getSustenanceRow().isEmpty());
            assertTrue(row.isEmpty());
        }

        @Test
        @DisplayName("constructor creates an empty lower row")
        void constructorCreatesEmptyLowerRow() {
            CardRow row = new CardRow(false);

            assertFalse(row.isUpperRow());
            assertEquals(0, row.getCharacterCount());
            assertTrue(row.getCharacterRow().isEmpty());
            assertTrue(row.getBuildingRow().isEmpty());
            assertTrue(row.getEventRow().isEmpty());
            assertTrue(row.getSustenanceRow().isEmpty());
            assertTrue(row.isEmpty());
        }
    }

    @Nested
    @DisplayName("defensive copies")
    class DefensiveCopiesTest {

        @Test
        @DisplayName("getCharacterRow returns a defensive copy")
        void getCharacterRowReturnsDefensiveCopy() {
            CardRow row = new CardRow(true);
            CharacterInterface first = character(1);
            CharacterInterface second = character(2);

            row.addCharacterCard(first);

            ArrayList<CharacterInterface> returned = row.getCharacterRow();
            returned.add(second);

            assertEquals(List.of(first), row.getCharacterRow());
        }

        @Test
        @DisplayName("getBuildingRow returns a defensive copy")
        void getBuildingRowReturnsDefensiveCopy() {
            CardRow row = new CardRow(true);
            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            row.refillBuildings(new ArrayList<>(List.of(first)));

            ArrayList<BuildingInterface> returned = row.getBuildingRow();
            returned.add(second);

            assertEquals(List.of(first), row.getBuildingRow());
        }

        @Test
        @DisplayName("getEventRow returns a defensive copy")
        void getEventRowReturnsDefensiveCopy() {
            CardRow row = new CardRow(true);
            EventInterface first = event(20);
            EventInterface second = event(21);

            row.addEventCard(first);

            ArrayList<EventInterface> returned = row.getEventRow();
            returned.add(second);

            assertEquals(List.of(first), row.getEventRow());
        }

        @Test
        @DisplayName("getSustenanceRow returns a defensive copy")
        void getSustenanceRowReturnsDefensiveCopy() {
            CardRow row = new CardRow(true);
            EventInterface first = sustenance(30);
            EventInterface second = sustenance(31);

            row.addSustenanceCard(first);

            ArrayList<EventInterface> returned = row.getSustenanceRow();
            returned.add(second);

            assertEquals(List.of(first), row.getSustenanceRow());
        }
    }

    @Nested
    @DisplayName("adding cards")
    class AddingCardsTest {

        @Test
        @DisplayName("addCharacterCard adds one character")
        void addCharacterCardAddsOneCharacter() {
            CardRow row = new CardRow(true);
            CharacterInterface character = character(1);

            row.addCharacterCard(character);

            assertEquals(1, row.getCharacterCount());
            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(1), row.getCharacterCards());
        }

        @Test
        @DisplayName("addEventCard adds one event")
        void addEventCardAddsOneEvent() {
            CardRow row = new CardRow(true);
            EventInterface event = event(20);

            row.addEventCard(event);

            assertEquals(List.of(event), row.getEventRow());
            assertEquals(List.of(20), row.getEventCardIds());
        }

        @Test
        @DisplayName("addSustenanceCard adds one sustenance")
        void addSustenanceCardAddsOneSustenance() {
            CardRow row = new CardRow(true);
            EventInterface sustenance = sustenance(30);

            row.addSustenanceCard(sustenance);

            assertEquals(List.of(sustenance), row.getSustenanceRow());
            assertEquals(List.of(30), row.getSustenanceCardIds());
        }

        @Test
        @DisplayName("addCharacters appends all characters preserving order")
        void addCharactersAppendsAllCharactersPreservingOrder() {
            CardRow row = new CardRow(false);
            CharacterInterface first = character(1);
            CharacterInterface second = character(2);

            row.addCharacters(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), row.getCharacterRow());
            assertEquals(List.of(1, 2), row.getCharacterCards());
            assertEquals(2, row.getCharacterCount());
        }

        @Test
        @DisplayName("addBuildings appends all buildings preserving order")
        void addBuildingsAppendsAllBuildingsPreservingOrder() {
            CardRow row = new CardRow(false);
            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            row.addBuildings(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), row.getBuildingRow());
            assertEquals(List.of(10, 11), row.getBuildingCardIds());
        }

        @Test
        @DisplayName("addEvents delegates to every event addToRow")
        void addEventsDelegatesToEveryEventAddToRow() {
            CardRow row = new CardRow(false);
            EventInterface first = event(20);
            EventInterface second = event(21);

            row.addEvents(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), row.getEventRow());
            assertEquals(List.of(20, 21), row.getEventCardIds());

            verify(first).addToRow(row);
            verify(second).addToRow(row);
        }

        @Test
        @DisplayName("addEvents can route sustenance cards through their addToRow implementation")
        void addEventsCanRouteSustenanceCardsThroughTheirAddToRowImplementation() {
            CardRow row = new CardRow(false);
            EventInterface first = sustenance(30);
            EventInterface second = sustenance(31);

            row.addEvents(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), row.getSustenanceRow());
            assertEquals(List.of(30, 31), row.getSustenanceCardIds());

            verify(first).addToRow(row);
            verify(second).addToRow(row);
        }
    }

    @Nested
    @DisplayName("refill")
    class RefillTest {

        @Test
        @DisplayName("refill adds tribe cards through polymorphic addToRow")
        void refillAddsTribeCardsThroughPolymorphicAddToRow() {
            CardRow row = new CardRow(true);

            CharacterInterface character = character(1);
            EventInterface event = event(20);
            EventInterface sustenance = sustenance(30);

            row.refill(new ArrayList<>(List.of(character, event, sustenance)));

            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(event), row.getEventRow());
            assertEquals(List.of(sustenance), row.getSustenanceRow());

            verify(character).addToRow(row);
            verify(event).addToRow(row);
            verify(sustenance).addToRow(row);
        }

        @Test
        @DisplayName("refill with empty list leaves row unchanged")
        void refillWithEmptyListLeavesRowUnchanged() {
            CardRow row = new CardRow(true);
            CharacterInterface existing = character(1);

            row.addCharacterCard(existing);
            row.refill(new ArrayList<>());

            assertEquals(List.of(existing), row.getCharacterRow());
        }

        @Test
        @DisplayName("refillBuildings works only on upper row")
        void refillBuildingsWorksOnlyOnUpperRow() {
            CardRow upperRow = new CardRow(true);
            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            upperRow.refillBuildings(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), upperRow.getBuildingRow());
            assertEquals(List.of(10, 11), upperRow.getBuildingCardIds());
        }

        @Test
        @DisplayName("refillBuildings on lower row throws IllegalStateException")
        void refillBuildingsOnLowerRowThrows() {
            CardRow lowerRow = new CardRow(false);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> lowerRow.refillBuildings(new ArrayList<>(List.of(building(10))))
            );

            assertEquals("refillBuildings called on lowerRow", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("searching cards")
    class SearchingCardsTest {

        @Test
        @DisplayName("getCardById returns matching character before buildings")
        void getCardByIdReturnsMatchingCharacter() {
            CardRow row = new CardRow(true);
            CharacterInterface character = character(1);
            BuildingInterface building = building(10);

            row.addCharacterCard(character);
            row.refillBuildings(new ArrayList<>(List.of(building)));

            Pickable found = row.getCardById(1);

            assertSame(character, found);
        }

        @Test
        @DisplayName("getCardById returns matching building")
        void getCardByIdReturnsMatchingBuilding() {
            CardRow row = new CardRow(true);
            CharacterInterface character = character(1);
            BuildingInterface building = building(10);

            row.addCharacterCard(character);
            row.refillBuildings(new ArrayList<>(List.of(building)));

            Pickable found = row.getCardById(10);

            assertSame(building, found);
        }

        @Test
        @DisplayName("getCardById throws when card is not found")
        void getCardByIdThrowsWhenCardIsNotFound() {
            CardRow row = new CardRow(true);
            row.addCharacterCard(character(1));
            row.refillBuildings(new ArrayList<>(List.of(building(10))));

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> row.getCardById(999)
            );

            assertEquals("Card not found", exception.getMessage());
        }

        @Test
        @DisplayName("containsCard returns true for character and building ids")
        void containsCardReturnsTrueForCharacterAndBuildingIds() {
            CardRow row = new CardRow(true);
            row.addCharacterCard(character(1));
            row.refillBuildings(new ArrayList<>(List.of(building(10))));

            assertTrue(row.containsCard(1));
            assertTrue(row.containsCard(10));
            assertFalse(row.containsCard(999));
        }
    }

    @Nested
    @DisplayName("removing cards")
    class RemovingCardsTest {

        @Test
        @DisplayName("removeCharacterCard removes existing character")
        void removeCharacterCardRemovesExistingCharacter() {
            CardRow row = new CardRow(true);
            CharacterInterface first = character(1);
            CharacterInterface second = character(2);

            row.addCharacters(new ArrayList<>(List.of(first, second)));

            row.removeCharacterCard(first);

            assertEquals(List.of(second), row.getCharacterRow());
            assertEquals(List.of(2), row.getCharacterCards());
        }

        @Test
        @DisplayName("removeBuildingCard removes existing building")
        void removeBuildingCardRemovesExistingBuilding() {
            CardRow row = new CardRow(true);
            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            row.refillBuildings(new ArrayList<>(List.of(first, second)));

            row.removeBuildingCard(first);

            assertEquals(List.of(second), row.getBuildingRow());
            assertEquals(List.of(11), row.getBuildingCardIds());
        }

        @Test
        @DisplayName("removing a card not present leaves row unchanged")
        void removingMissingCardLeavesRowUnchanged() {
            CardRow row = new CardRow(true);
            CharacterInterface existing = character(1);
            CharacterInterface missing = character(2);

            row.addCharacterCard(existing);

            row.removeCharacterCard(missing);

            assertEquals(List.of(existing), row.getCharacterRow());
        }
    }

    @Nested
    @DisplayName("clearing rows")
    class ClearingRowsTest {

        @Test
        @DisplayName("clearLowerRowTribeCards clears characters and events on lower row but not sustenances")
        void clearLowerRowTribeCardsClearsCharactersAndEventsOnLowerRow() {
            CardRow lowerRow = new CardRow(false);
            CharacterInterface character = character(1);
            EventInterface event = event(20);
            EventInterface sustenance = sustenance(30);

            lowerRow.addCharacterCard(character);
            lowerRow.addEventCard(event);
            lowerRow.addSustenanceCard(sustenance);

            lowerRow.clearLowerRowTribeCards();

            assertTrue(lowerRow.getCharacterRow().isEmpty());
            assertTrue(lowerRow.getEventRow().isEmpty());
            assertEquals(List.of(sustenance), lowerRow.getSustenanceRow());
        }

        @Test
        @DisplayName("clearLowerRowTribeCards on upper row throws IllegalStateException")
        void clearLowerRowTribeCardsOnUpperRowThrows() {
            CardRow upperRow = new CardRow(true);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    upperRow::clearLowerRowTribeCards
            );

            assertEquals("clearLowerRowTribeCards called on upperRow", exception.getMessage());
        }

        @Test
        @DisplayName("clearLowerRowBuildings clears buildings")
        void clearLowerRowBuildingsClearsBuildings() {
            CardRow row = new CardRow(false);
            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            row.addBuildings(new ArrayList<>(List.of(first, second)));

            row.clearLowerRowBuildings();

            assertTrue(row.getBuildingRow().isEmpty());
            assertTrue(row.getBuildingCardIds().isEmpty());
        }

        @Test
        @DisplayName("clearSustenances clears only sustenance row")
        void clearSustenancesClearsOnlySustenanceRow() {
            CardRow row = new CardRow(false);
            CharacterInterface character = character(1);
            EventInterface event = event(20);
            EventInterface sustenance = sustenance(30);

            row.addCharacterCard(character);
            row.addEventCard(event);
            row.addSustenanceCard(sustenance);

            row.clearSustenances();

            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(event), row.getEventRow());
            assertTrue(row.getSustenanceRow().isEmpty());
        }

        @Test
        @DisplayName("clearEvents clears only event row")
        void clearEventsClearsOnlyEventRow() {
            CardRow row = new CardRow(false);
            CharacterInterface character = character(1);
            EventInterface event = event(20);
            EventInterface sustenance = sustenance(30);

            row.addCharacterCard(character);
            row.addEventCard(event);
            row.addSustenanceCard(sustenance);

            row.clearEvents();

            assertEquals(List.of(character), row.getCharacterRow());
            assertTrue(row.getEventRow().isEmpty());
            assertEquals(List.of(sustenance), row.getSustenanceRow());
        }
    }

    @Nested
    @DisplayName("shifting rows")
    class ShiftingRowsTest {

        @Test
        @DisplayName("shiftRow moves characters, events and sustenances from upper to lower row")
        void shiftRowMovesTribeCardsFromUpperToLowerRow() {
            CardRow upperRow = new CardRow(true);
            CardRow lowerRow = new CardRow(false);

            CharacterInterface character = character(1);
            EventInterface event = event(20);
            EventInterface sustenance = sustenance(30);
            BuildingInterface building = building(10);

            upperRow.addCharacterCard(character);
            upperRow.addEventCard(event);
            upperRow.addSustenanceCard(sustenance);
            upperRow.refillBuildings(new ArrayList<>(List.of(building)));

            upperRow.shiftRow(lowerRow);

            assertTrue(upperRow.getCharacterRow().isEmpty());
            assertTrue(upperRow.getEventRow().isEmpty());
            assertTrue(upperRow.getSustenanceRow().isEmpty());

            assertEquals(List.of(character), lowerRow.getCharacterRow());
            assertEquals(List.of(event), lowerRow.getEventRow());
            assertEquals(List.of(sustenance), lowerRow.getSustenanceRow());

            assertEquals(List.of(building), upperRow.getBuildingRow());
            assertTrue(lowerRow.getBuildingRow().isEmpty());
        }

        @Test
        @DisplayName("shiftRow called on lower row throws IllegalArgumentException")
        void shiftRowCalledOnLowerRowThrows() {
            CardRow lowerRow = new CardRow(false);
            CardRow anotherLowerRow = new CardRow(false);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> lowerRow.shiftRow(anotherLowerRow)
            );

            assertEquals(
                    "shiftRow must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftRow with upper row as destination throws IllegalArgumentException")
        void shiftRowWithUpperDestinationThrows() {
            CardRow upperRow = new CardRow(true);
            CardRow anotherUpperRow = new CardRow(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> upperRow.shiftRow(anotherUpperRow)
            );

            assertEquals(
                    "shiftRow must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftBuildings moves buildings from upper to lower row")
        void shiftBuildingsMovesBuildingsFromUpperToLowerRow() {
            CardRow upperRow = new CardRow(true);
            CardRow lowerRow = new CardRow(false);

            BuildingInterface first = building(10);
            BuildingInterface second = building(11);

            upperRow.refillBuildings(new ArrayList<>(List.of(first, second)));

            upperRow.shiftBuildings(lowerRow);

            assertTrue(upperRow.getBuildingRow().isEmpty());
            assertEquals(List.of(first, second), lowerRow.getBuildingRow());
            assertEquals(List.of(10, 11), lowerRow.getBuildingCardIds());
        }

        @Test
        @DisplayName("shiftBuildings called on lower row throws IllegalArgumentException")
        void shiftBuildingsCalledOnLowerRowThrows() {
            CardRow lowerRow = new CardRow(false);
            CardRow anotherLowerRow = new CardRow(false);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> lowerRow.shiftBuildings(anotherLowerRow)
            );

            assertEquals(
                    "shiftBuildings must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftBuildings with upper row as destination throws IllegalArgumentException")
        void shiftBuildingsWithUpperDestinationThrows() {
            CardRow upperRow = new CardRow(true);
            CardRow anotherUpperRow = new CardRow(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> upperRow.shiftBuildings(anotherUpperRow)
            );

            assertEquals(
                    "shiftBuildings must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }
    }

    @Nested
    @DisplayName("empty state")
    class EmptyStateTest {

        @Test
        @DisplayName("isEmpty ignores events and sustenances according to current implementation")
        void isEmptyIgnoresEventsAndSustenancesAccordingToCurrentImplementation() {
            CardRow row = new CardRow(true);

            row.addEventCard(event(20));
            row.addSustenanceCard(sustenance(30));

            assertTrue(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty returns false when characters are present")
        void isEmptyReturnsFalseWhenCharactersArePresent() {
            CardRow row = new CardRow(true);

            row.addCharacterCard(character(1));

            assertFalse(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty returns false when buildings are present")
        void isEmptyReturnsFalseWhenBuildingsArePresent() {
            CardRow row = new CardRow(true);

            row.refillBuildings(new ArrayList<>(List.of(building(10))));

            assertFalse(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty returns true again after clearing characters and buildings")
        void isEmptyReturnsTrueAfterClearingCharactersAndBuildings() {
            CardRow row = new CardRow(false);

            CharacterInterface character = character(1);
            BuildingInterface building = building(10);

            row.addCharacterCard(character);
            row.addBuildings(new ArrayList<>(List.of(building)));

            row.removeCharacterCard(character);
            row.clearLowerRowBuildings();

            assertTrue(row.isEmpty());
        }
    }
}