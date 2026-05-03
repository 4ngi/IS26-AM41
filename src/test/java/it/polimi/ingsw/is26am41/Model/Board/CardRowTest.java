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

class CardRowTest {

    private CharacterInterface characterWithId(int id) {
        CharacterInterface character = mock(CharacterInterface.class);
        when(character.getId()).thenReturn(id);
        return character;
    }

    private BuildingInterface buildingWithId(int id) {
        BuildingInterface building = mock(BuildingInterface.class);
        when(building.getId()).thenReturn(id);
        return building;
    }

    private EventInterface eventWithId(int id) {
        EventInterface event = mock(EventInterface.class);
        when(event.getId()).thenReturn(id);
        return event;
    }

    @Nested
    @DisplayName("Initialization and getters")
    class InitializationAndGetterTest {

        @Test
        @DisplayName("Upper row starts empty")
        void upperRowStartsEmpty() {
            CardRow row = new CardRow(true);

            assertTrue(row.isUpperRow());
            assertEquals(0, row.getCharacterCount());

            assertTrue(row.getCharacterRow().isEmpty());
            assertTrue(row.getEventRow().isEmpty());
            assertTrue(row.getSustenanceRow().isEmpty());
            assertTrue(row.getBuildingRow().isEmpty());

            assertTrue(row.getCharacterCards().isEmpty());
            assertTrue(row.getEventCardIds().isEmpty());
            assertTrue(row.getSustenanceCardIds().isEmpty());
            assertTrue(row.getBuildingCardIds().isEmpty());

            assertTrue(row.isEmpty());
        }

        @Test
        @DisplayName("Lower row starts empty")
        void lowerRowStartsEmpty() {
            CardRow row = new CardRow(false);

            assertFalse(row.isUpperRow());
            assertEquals(0, row.getCharacterCount());
            assertTrue(row.isEmpty());
        }

        @Test
        @DisplayName("Getters return defensive copies")
        void gettersReturnDefensiveCopies() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(1);
            EventInterface event = eventWithId(2);
            EventInterface sustenance = eventWithId(3);
            BuildingInterface building = buildingWithId(4);

            row.addCharacterCard(character);
            row.addEventCard(event);
            row.addSustenanceCard(sustenance);
            row.addBuildings(new ArrayList<>(List.of(building)));

            row.getCharacterRow().clear();
            row.getEventRow().clear();
            row.getSustenanceRow().clear();
            row.getBuildingRow().clear();

            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(event), row.getEventRow());
            assertEquals(List.of(sustenance), row.getSustenanceRow());
            assertEquals(List.of(building), row.getBuildingRow());
        }
    }

    @Nested
    @DisplayName("Adding cards and id extraction")
    class AddAndIdTest {

        @Test
        @DisplayName("add methods add cards to correct rows")
        void addMethodsAddCardsToCorrectRows() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(10);
            EventInterface event = eventWithId(20);
            EventInterface sustenance = eventWithId(30);
            BuildingInterface building = buildingWithId(40);

            row.addCharacterCard(character);
            row.addEventCard(event);
            row.addSustenanceCard(sustenance);
            row.addBuildings(new ArrayList<>(List.of(building)));

            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(event), row.getEventRow());
            assertEquals(List.of(sustenance), row.getSustenanceRow());
            assertEquals(List.of(building), row.getBuildingRow());

            assertEquals(1, row.getCharacterCount());
        }

        @Test
        @DisplayName("Adding multiple buildings preserves order")
        void addingMultipleBuildingsPreservesOrder() {
            CardRow row = new CardRow(true);

            BuildingInterface first = buildingWithId(1);
            BuildingInterface second = buildingWithId(2);

            row.addBuildings(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), row.getBuildingRow());
            assertEquals(List.of(1, 2), row.getBuildingCardIds());
        }

        @Test
        @DisplayName("Id getters return ids in row order")
        void idGettersReturnIdsInRowOrder() {
            CardRow row = new CardRow(true);

            row.addCharacterCard(characterWithId(1));
            row.addCharacterCard(characterWithId(2));

            row.addEventCard(eventWithId(3));
            row.addEventCard(eventWithId(4));

            row.addSustenanceCard(eventWithId(5));
            row.addSustenanceCard(eventWithId(6));

            row.addBuildings(new ArrayList<>(List.of(
                    buildingWithId(7),
                    buildingWithId(8)
            )));

            assertEquals(List.of(1, 2), row.getCharacterCards());
            assertEquals(List.of(3, 4), row.getEventCardIds());
            assertEquals(List.of(5, 6), row.getSustenanceCardIds());
            assertEquals(List.of(7, 8), row.getBuildingCardIds());
        }
    }

    @Nested
    @DisplayName("Removing cards")
    class RemoveTest {

        @Test
        @DisplayName("removeCharacterCard removes selected character")
        void removeCharacterCardRemovesSelectedCharacter() {
            CardRow row = new CardRow(true);

            CharacterInterface first = characterWithId(1);
            CharacterInterface second = characterWithId(2);

            row.addCharacterCard(first);
            row.addCharacterCard(second);

            row.removeCharacterCard(first);

            assertEquals(List.of(second), row.getCharacterRow());
            assertEquals(1, row.getCharacterCount());
        }

        @Test
        @DisplayName("removeBuildingCard removes selected building")
        void removeBuildingCardRemovesSelectedBuilding() {
            CardRow row = new CardRow(true);

            BuildingInterface first = buildingWithId(1);
            BuildingInterface second = buildingWithId(2);

            row.addBuildings(new ArrayList<>(List.of(first, second)));

            row.removeBuildingCard(second);

            assertEquals(List.of(first), row.getBuildingRow());
        }

        @Test
        @DisplayName("Removing missing character leaves row unchanged")
        void removingMissingCharacterLeavesRowUnchanged() {
            CardRow row = new CardRow(true);

            CharacterInterface existing = characterWithId(1);
            CharacterInterface missing = characterWithId(2);

            row.addCharacterCard(existing);
            row.removeCharacterCard(missing);

            assertEquals(List.of(existing), row.getCharacterRow());
        }

        @Test
        @DisplayName("Removing missing building leaves row unchanged")
        void removingMissingBuildingLeavesRowUnchanged() {
            CardRow row = new CardRow(true);

            BuildingInterface existing = buildingWithId(1);
            BuildingInterface missing = buildingWithId(2);

            row.addBuildings(new ArrayList<>(List.of(existing)));
            row.removeBuildingCard(missing);

            assertEquals(List.of(existing), row.getBuildingRow());
        }
    }

    @Nested
    @DisplayName("Search and containment")
    class SearchAndContainmentTest {

        @Test
        @DisplayName("getCardById returns matching character")
        void getCardByIdReturnsMatchingCharacter() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(10);
            BuildingInterface building = buildingWithId(20);

            row.addCharacterCard(character);
            row.addBuildings(new ArrayList<>(List.of(building)));

            Pickable result = row.getCardById(10);

            assertSame(character, result);
        }

        @Test
        @DisplayName("getCardById returns matching building when no character matches")
        void getCardByIdReturnsMatchingBuilding() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(10);
            BuildingInterface building = buildingWithId(20);

            row.addCharacterCard(character);
            row.addBuildings(new ArrayList<>(List.of(building)));

            Pickable result = row.getCardById(20);

            assertSame(building, result);
        }

        @Test
        @DisplayName("getCardById gives priority to character when character and building share id")
        void getCardByIdGivesPriorityToCharacterWhenIdsOverlap() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(10);
            BuildingInterface building = buildingWithId(10);

            row.addCharacterCard(character);
            row.addBuildings(new ArrayList<>(List.of(building)));

            Pickable result = row.getCardById(10);

            assertSame(character, result);
        }

        @Test
        @DisplayName("getCardById throws when id is not present")
        void getCardByIdThrowsWhenIdIsMissing() {
            CardRow row = new CardRow(true);

            row.addCharacterCard(characterWithId(1));
            row.addBuildings(new ArrayList<>(List.of(buildingWithId(2))));

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> row.getCardById(99)
            );

            assertEquals("Card not found", exception.getMessage());
        }

        @Test
        @DisplayName("containsCard checks character and building rows")
        void containsCardChecksCharacterAndBuildingRows() {
            CardRow row = new CardRow(true);

            row.addCharacterCard(characterWithId(1));
            row.addBuildings(new ArrayList<>(List.of(buildingWithId(2))));

            assertTrue(row.containsCard(1));
            assertTrue(row.containsCard(2));
            assertFalse(row.containsCard(99));
        }

        @Test
        @DisplayName("containsCard does not consider event and sustenance rows")
        void containsCardDoesNotConsiderEventAndSustenanceRows() {
            CardRow row = new CardRow(true);

            row.addEventCard(eventWithId(3));
            row.addSustenanceCard(eventWithId(4));

            assertFalse(row.containsCard(3));
            assertFalse(row.containsCard(4));
        }
    }

    @Nested
    @DisplayName("Shift operations")
    class ShiftTest {

        @Test
        @DisplayName("shiftRow moves characters, events and sustenance from upper to lower row")
        void shiftRowMovesTribeCardsFromUpperToLower() {
            CardRow upper = new CardRow(true);
            CardRow lower = new CardRow(false);

            CharacterInterface character = characterWithId(1);

            EventInterface event = eventWithId(2);
            doAnswer(invocation -> {
                CardRowInterface targetRow = invocation.getArgument(0);
                targetRow.addEventCard(event);
                return null;
            }).when(event).addToRow(any(CardRowInterface.class));

            EventInterface sustenance = eventWithId(3);
            doAnswer(invocation -> {
                CardRowInterface targetRow = invocation.getArgument(0);
                targetRow.addSustenanceCard(sustenance);
                return null;
            }).when(sustenance).addToRow(any(CardRowInterface.class));

            upper.addCharacterCard(character);
            upper.addEventCard(event);
            upper.addSustenanceCard(sustenance);

            upper.shiftRow(lower);

            assertTrue(upper.getCharacterRow().isEmpty());
            assertTrue(upper.getEventRow().isEmpty());
            assertTrue(upper.getSustenanceRow().isEmpty());

            assertEquals(List.of(character), lower.getCharacterRow());
            assertEquals(List.of(event), lower.getEventRow());
            assertEquals(List.of(sustenance), lower.getSustenanceRow());
        }

        @Test
        @DisplayName("shiftRow throws when called on lower row")
        void shiftRowThrowsWhenCalledOnLowerRow() {
            CardRow lower = new CardRow(false);
            CardRow target = new CardRow(false);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> lower.shiftRow(target)
            );

            assertEquals(
                    "shiftRow must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftRow throws when target row is upper row")
        void shiftRowThrowsWhenTargetIsUpperRow() {
            CardRow upper = new CardRow(true);
            CardRow target = new CardRow(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> upper.shiftRow(target)
            );

            assertEquals(
                    "shiftRow must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftBuildings moves buildings from upper to lower row")
        void shiftBuildingsMovesBuildingsFromUpperToLower() {
            CardRow upper = new CardRow(true);
            CardRow lower = new CardRow(false);

            BuildingInterface first = buildingWithId(1);
            BuildingInterface second = buildingWithId(2);

            upper.addBuildings(new ArrayList<>(List.of(first, second)));

            upper.shiftBuildings(lower);

            assertTrue(upper.getBuildingRow().isEmpty());
            assertEquals(List.of(first, second), lower.getBuildingRow());
        }

        @Test
        @DisplayName("shiftBuildings throws when called on lower row")
        void shiftBuildingsThrowsWhenCalledOnLowerRow() {
            CardRow lower = new CardRow(false);
            CardRow target = new CardRow(false);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> lower.shiftBuildings(target)
            );

            assertEquals(
                    "shiftBuildings must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }

        @Test
        @DisplayName("shiftBuildings throws when target row is upper row")
        void shiftBuildingsThrowsWhenTargetIsUpperRow() {
            CardRow upper = new CardRow(true);
            CardRow target = new CardRow(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> upper.shiftBuildings(target)
            );

            assertEquals(
                    "shiftBuildings must be called on upperRow with a lowerRow as argument",
                    exception.getMessage()
            );
        }
    }

    @Nested
    @DisplayName("Clear operations")
    class ClearTest {

        @Test
        @DisplayName("clearLowerRowTribeCards clears characters and events on lower row but not sustenance")
        void clearLowerRowTribeCardsClearsCharactersAndEventsButNotSustenance() {
            CardRow lower = new CardRow(false);

            CharacterInterface character = characterWithId(1);
            EventInterface event = eventWithId(2);
            EventInterface sustenance = eventWithId(3);

            lower.addCharacterCard(character);
            lower.addEventCard(event);
            lower.addSustenanceCard(sustenance);

            lower.clearLowerRowTribeCards();

            assertTrue(lower.getCharacterRow().isEmpty());
            assertTrue(lower.getEventRow().isEmpty());
            assertEquals(List.of(sustenance), lower.getSustenanceRow());
        }

        @Test
        @DisplayName("clearLowerRowTribeCards throws when called on upper row")
        void clearLowerRowTribeCardsThrowsWhenCalledOnUpperRow() {
            CardRow upper = new CardRow(true);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    upper::clearLowerRowTribeCards
            );

            assertEquals("clearLowerRowTribeCards called on upperRow", exception.getMessage());
        }

        @Test
        @DisplayName("clearLowerRowBuildings clears buildings")
        void clearLowerRowBuildingsClearsBuildings() {
            CardRow row = new CardRow(false);

            row.addBuildings(new ArrayList<>(List.of(
                    buildingWithId(1),
                    buildingWithId(2)
            )));

            row.clearLowerRowBuildings();

            assertTrue(row.getBuildingRow().isEmpty());
        }

        @Test
        @DisplayName("clearLowerRowBuildings currently also clears upper row buildings")
        void clearLowerRowBuildingsAlsoClearsUpperRowBuildings() {
            CardRow upper = new CardRow(true);

            upper.addBuildings(new ArrayList<>(List.of(
                    buildingWithId(1),
                    buildingWithId(2)
            )));

            upper.clearLowerRowBuildings();

            assertTrue(upper.getBuildingRow().isEmpty());
        }
    }

    @Nested
    @DisplayName("Refill operations")
    class RefillTest {

        @Test
        @DisplayName("refill delegates addToRow to every drawn tribe card")
        void refillDelegatesAddToRowToEveryDrawnCard() {
            CardRow row = new CardRow(true);

            TribeCardInterface firstCard = mock(TribeCardInterface.class);
            TribeCardInterface secondCard = mock(TribeCardInterface.class);

            row.refill(new ArrayList<>(List.of(firstCard, secondCard)));

            verify(firstCard).addToRow(row);
            verify(secondCard).addToRow(row);
        }

        @Test
        @DisplayName("refill can populate row through card addToRow behavior")
        void refillCanPopulateRowThroughCardAddToRowBehavior() {
            CardRow row = new CardRow(true);

            CharacterInterface character = characterWithId(1);
            EventInterface event = eventWithId(2);

            doAnswer(invocation -> {
                CardRowInterface targetRow = invocation.getArgument(0);
                targetRow.addCharacterCard(character);
                return null;
            }).when(character).addToRow(any(CardRowInterface.class));

            doAnswer(invocation -> {
                CardRowInterface targetRow = invocation.getArgument(0);
                targetRow.addEventCard(event);
                return null;
            }).when(event).addToRow(any(CardRowInterface.class));

            ArrayList<TribeCardInterface> drawnCards = new ArrayList<>();
            drawnCards.add(character);
            drawnCards.add(event);

            row.refill(drawnCards);

            assertEquals(List.of(character), row.getCharacterRow());
            assertEquals(List.of(event), row.getEventRow());
        }

        @Test
        @DisplayName("refill with empty list leaves row unchanged")
        void refillWithEmptyListLeavesRowUnchanged() {
            CardRow row = new CardRow(true);

            row.refill(new ArrayList<>());

            assertTrue(row.getCharacterRow().isEmpty());
            assertTrue(row.getEventRow().isEmpty());
            assertTrue(row.getSustenanceRow().isEmpty());
        }

        @Test
        @DisplayName("refillBuildings adds buildings on upper row")
        void refillBuildingsAddsBuildingsOnUpperRow() {
            CardRow upper = new CardRow(true);

            BuildingInterface first = buildingWithId(1);
            BuildingInterface second = buildingWithId(2);

            upper.refillBuildings(new ArrayList<>(List.of(first, second)));

            assertEquals(List.of(first, second), upper.getBuildingRow());
        }

        @Test
        @DisplayName("refillBuildings with empty list keeps upper row unchanged")
        void refillBuildingsWithEmptyListKeepsUpperRowUnchanged() {
            CardRow upper = new CardRow(true);

            upper.refillBuildings(new ArrayList<>());

            assertTrue(upper.getBuildingRow().isEmpty());
        }

        @Test
        @DisplayName("refillBuildings throws when called on lower row")
        void refillBuildingsThrowsWhenCalledOnLowerRow() {
            CardRow lower = new CardRow(false);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> lower.refillBuildings(new ArrayList<>(List.of(buildingWithId(1))))
            );

            assertEquals("refillBuildings called on lowerRow", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("isEmpty")
    class IsEmptyTest {

        @Test
        @DisplayName("isEmpty is true when character and building rows are empty")
        void isEmptyIsTrueWhenCharacterAndBuildingRowsAreEmpty() {
            CardRow row = new CardRow(true);

            assertTrue(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty becomes false when character row is not empty")
        void isEmptyBecomesFalseWhenCharacterRowIsNotEmpty() {
            CardRow row = new CardRow(true);

            row.addCharacterCard(characterWithId(1));

            assertFalse(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty becomes false when building row is not empty")
        void isEmptyBecomesFalseWhenBuildingRowIsNotEmpty() {
            CardRow row = new CardRow(true);

            row.addBuildings(new ArrayList<>(List.of(buildingWithId(1))));

            assertFalse(row.isEmpty());
        }

        @Test
        @DisplayName("isEmpty ignores event and sustenance rows according to current implementation")
        void isEmptyIgnoresEventAndSustenanceRows() {
            CardRow row = new CardRow(true);

            row.addEventCard(eventWithId(1));
            row.addSustenanceCard(eventWithId(2));

            assertTrue(row.isEmpty());
        }
    }
}