package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardRowTest {

    private CardRow upperRow;
    private CardRow lowerRow;

    private FakeCharacterCard character1;
    private FakeCharacterCard character2;
    private FakeEventCard event1;
    private FakeEventCard event2;
    private FakeBuildingCard building1;
    private FakeBuildingCard building2;
    private FakeTribeCard tribeCard1;
    private FakeTribeCard tribeCard2;

    @BeforeEach
    void setUp() {
        upperRow = new CardRow(true);
        lowerRow = new CardRow(false);

        character1 = new FakeCharacterCard();
        character2 = new FakeCharacterCard();
        event1 = new FakeEventCard();
        event2 = new FakeEventCard();
        building1 = new FakeBuildingCard();
        building2 = new FakeBuildingCard();
        tribeCard1 = new FakeTribeCard();
        tribeCard2 = new FakeTribeCard();
    }

    @Test
    void constructorShouldInitializeUpperRowCorrectly() {
        assertTrue(upperRow.isUpperRow());
        assertTrue(upperRow.getEventRow().isEmpty());
        assertTrue(upperRow.isEmpty());
    }

    @Test
    void constructorShouldInitializeLowerRowCorrectly() {
        assertFalse(lowerRow.isUpperRow());
        assertTrue(lowerRow.getEventRow().isEmpty());
        assertTrue(lowerRow.isEmpty());
    }

    @Test
    void getEventRowShouldReturnCopyAndNotExposeInternalList() {
        upperRow.addEventCard(event1);

        ArrayList<EventCardInterface> returnedEvents = upperRow.getEventRow();
        assertEquals(1, returnedEvents.size());
        assertTrue(returnedEvents.contains(event1));

        returnedEvents.clear();

        assertEquals(1, upperRow.getEventRow().size());
        assertTrue(upperRow.getEventRow().contains(event1));
    }

    @Test
    void addCharacterCardShouldMakeRowNonEmpty() {
        upperRow.addCharacterCard(character1);
        assertFalse(upperRow.isEmpty());
    }

    @Test
    void removeCharacterCardShouldMakeRowEmpty() {
        upperRow.addCharacterCard(character1);
        upperRow.removeCharacterCard(character1);
        assertTrue(upperRow.isEmpty());
    }

    @Test
    void addEventCardShouldAddEventsToEventRow() {
        upperRow.addEventCard(event1);
        upperRow.addEventCard(event2);

        ArrayList<EventCardInterface> events = upperRow.getEventRow();

        assertEquals(2, events.size());
        assertTrue(events.contains(event1));
        assertTrue(events.contains(event2));
    }

    @Test
    void shiftRowsShouldMoveCharactersAndEventsFromUpperToLower() {
        upperRow.addCharacterCard(character1);
        upperRow.addCharacterCard(character2);
        upperRow.addEventCard(event1);
        upperRow.addEventCard(event2);

        upperRow.shiftRows(lowerRow);

        assertTrue(upperRow.isEmpty());
        assertTrue(upperRow.getEventRow().isEmpty());

        assertEquals(2, lowerRow.getEventRow().size());
        assertTrue(lowerRow.getEventRow().contains(event1));
        assertTrue(lowerRow.getEventRow().contains(event2));

        assertFalse(lowerRow.isEmpty());

        lowerRow.removeCharacterCard(character1);
        assertFalse(lowerRow.isEmpty());

        lowerRow.removeCharacterCard(character2);

        assertTrue(lowerRow.isEmpty());
        assertEquals(2, lowerRow.getEventRow().size());
    }

    @Test
    void shiftRowsShouldThrowIfCalledFromLowerRow() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> lowerRow.shiftRows(upperRow)
        );

        assertEquals("Invalid row shift", exception.getMessage());
    }

    @Test
    void shiftRowsShouldThrowIfTargetIsUpperRow() {
        CardRow anotherUpperRow = new CardRow(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> upperRow.shiftRows(anotherUpperRow)
        );

        assertEquals("Invalid row shift", exception.getMessage());
    }

    @Test
    void clearLowerRowShouldClearCharactersAndEvents() {
        lowerRow.addCharacterCard(character1);
        lowerRow.addEventCard(event1);

        lowerRow.clearLowerRowPickables();

        assertTrue(lowerRow.isEmpty());
        assertTrue(lowerRow.getEventRow().isEmpty());
    }

    @Test
    void clearLowerRowShouldThrowIfCalledOnUpperRow() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                upperRow::clearLowerRowPickables
        );

        assertEquals("Cannot clear upper row as lower row", exception.getMessage());
    }

    @Test
    void refillShouldCallAddToRowOnEachDrawnCard() {
        ArrayList<TribeCardInterface> drawnCards = new ArrayList<>();
        drawnCards.add(tribeCard1);
        drawnCards.add(tribeCard2);

        upperRow.refill(drawnCards);

        assertTrue(tribeCard1.addToRowCalled);
        assertTrue(tribeCard2.addToRowCalled);
        assertSame(upperRow, tribeCard1.receivedRow);
        assertSame(upperRow, tribeCard2.receivedRow);
    }

    @Test
    void refillWithEmptyListShouldDoNothing() {
        ArrayList<TribeCardInterface> drawnCards = new ArrayList<>();
        assertDoesNotThrow(() -> upperRow.refill(drawnCards));
    }

    @Test
    void shiftBuildingsShouldMoveBuildingsFromUpperToLower() {
        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building1);
        buildings.add(building2);

        upperRow.refillBuildings(buildings);
        assertFalse(upperRow.isEmpty());

        upperRow.shiftBuildings(lowerRow);

        assertTrue(upperRow.isEmpty());
        assertFalse(lowerRow.isEmpty());

        lowerRow.removeBuildingCard(building1);
        assertFalse(lowerRow.isEmpty());

        lowerRow.removeBuildingCard(building2);
        assertTrue(lowerRow.isEmpty());
    }

    @Test
    void shiftBuildingsShouldThrowIfCalledFromLowerRow() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> lowerRow.shiftBuildings(upperRow)
        );

        assertEquals("Buildings can only be shifted from upper row to lower row", exception.getMessage());
    }

    @Test
    void shiftBuildingsShouldThrowIfTargetIsUpperRow() {
        CardRow anotherUpperRow = new CardRow(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> upperRow.shiftBuildings(anotherUpperRow)
        );

        assertEquals("Buildings can only be shifted from upper row to lower row", exception.getMessage());
    }

    @Test
    void refillBuildingsShouldAddBuildingsOnlyToUpperRow() {
        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building1);
        buildings.add(building2);

        upperRow.refillBuildings(buildings);

        assertFalse(upperRow.isEmpty());

        upperRow.removeBuildingCard(building1);
        assertFalse(upperRow.isEmpty());

        upperRow.removeBuildingCard(building2);
        assertTrue(upperRow.isEmpty());
    }

    @Test
    void refillBuildingsShouldThrowIfCalledOnLowerRow() {
        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building1);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> lowerRow.refillBuildings(buildings)
        );

        assertEquals("Cannot reveal buildings in lower row", exception.getMessage());
    }

    @Test
    void isEmptyShouldIgnoreEventsAccordingToCurrentImplementation() {
        upperRow.addEventCard(event1);

        assertTrue(upperRow.isEmpty());
        assertEquals(1, upperRow.getEventRow().size());
    }

    @Test
    void discardBuildingsShouldClearAllBuildings() {
        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building1);
        buildings.add(building2);

        upperRow.refillBuildings(buildings);
        assertFalse(upperRow.isEmpty());

        upperRow.clearLowerRowBuildings();

        assertTrue(upperRow.isEmpty());
    }

    @Test
    void discardBuildingsShouldNotAffectCharactersOrEvents() {
        upperRow.addCharacterCard(character1);
        upperRow.addEventCard(event1);

        ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
        buildings.add(building1);
        upperRow.refillBuildings(buildings);

        upperRow.clearLowerRowBuildings();

        assertFalse(upperRow.isEmpty());
        assertEquals(1, upperRow.getEventRow().size());

        upperRow.removeCharacterCard(character1);

        // resta solo l'evento, ma isEmpty() comunque restituisce true
        assertTrue(upperRow.isEmpty());
        assertEquals(1, upperRow.getEventRow().size());
    }

    // ---------------------------------------------------
    // FAKE CLASSES
    // ---------------------------------------------------

    private static class FakeCharacterCard implements CharacterCardInterface {

        @Override
        public boolean addToTribe(PlayerInterface playerInterface) {
            return true;
        }

        @Override
        public void addToRow(CardRowInterface cardRowInterface) {
        }

        @Override
        public Era getEra() {
            return Era.FIRST;
        }

        @Override
        public void removeFromRow(CardRowInterface cardRowInterface) {
        }
    }

    private static class FakeBuildingCard implements BuildingCardInterface {

        @Override
        public int getFoodCost() {
            return 0;
        }

        @Override
        public int getPP() {
            return 0;
        }

        @Override
        public boolean addToTribe(PlayerInterface playerInterface) {
            return true;
        }

        @Override
        public void removeFromRow(CardRowInterface cardRowInterface) {
        }

        @Override
        public void onCardAdded(PlayerInterface player) {

        }

        @Override
        public void onEndRound(PlayerInterface player) {

        }

        @Override
        public void onEndGame(PlayerInterface player) {

        }

        @Override
        public void onHunterEvent(PlayerInterface player) {

        }

        @Override
        public void onArtistEvent(PlayerInterface player) {

        }

        @Override
        public void onShamanEvent(PlayerInterface player) {

        }

        @Override
        public void onSusEvent(PlayerInterface player) {

        }

        @Override
        public void onCardAdded(Pickable pickable, PlayerInterface player) {
        }

        @Override
        public void onEndRound() {
        }

        @Override
        public void onEndGame() {
        }

        @Override
        public void onEvent() {
        }
    }

    private static class FakeTribeCard implements TribeCardInterface {
        boolean addToRowCalled = false;
        CardRowInterface receivedRow = null;

        @Override
        public void addToRow(CardRowInterface cardRowInterface) {
            addToRowCalled = true;
            receivedRow = cardRowInterface;
        }

        @Override
        public Era getEra() {
            return Era.FIRST;
        }
    }

    private static class FakeEventCard implements EventCardInterface {

        @Override
        public boolean isFinal() {
            return false;
        }

        @Override
        public int getPPWinner() {
            return 0;
        }

        @Override
        public int getPPLoser() {
            return 0;
        }

        @Override
        public int getMinArtistsToWin() {
            return 0;
        }

        @Override
        public void resolveEvent(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {

        }

        @Override
        public void addToRow(CardRowInterface cardRowInterface) {
        }

    }
}