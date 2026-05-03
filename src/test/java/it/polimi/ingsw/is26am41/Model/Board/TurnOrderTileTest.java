package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TurnOrderTileTest {

    private TurnOrderSlot slot(int position) {
        return new TurnOrderSlot(position, 0, 0);
    }

    @Nested
    @DisplayName("Unit tests")
    class UnitTests {

        @Test
        @DisplayName("getSlots returns slots in original order")
        void getSlotsReturnsOriginalSlots() {
            TurnOrderSlot slotA = new TurnOrderSlot(1, 0, 2);
            TurnOrderSlot slotB = new TurnOrderSlot(2, 1, 3);

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            assertEquals(List.of(slotA, slotB), tile.getSlots());
        }

        @Test
        @DisplayName("areAllSlotsFree returns true when no slot is busy")
        void areAllSlotsFreeReturnsTrueWhenNoSlotIsBusy() {
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));

            assertTrue(tile.areAllSlotsFree());
        }

        @Test
        @DisplayName("areAllSlotsFree returns false when at least one slot is busy")
        void areAllSlotsFreeReturnsFalseWhenOneSlotIsBusy() {
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);

            slotB.setPlayer(mock(PlayerInterface.class));

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            assertFalse(tile.areAllSlotsFree());
        }

        @Test
        @DisplayName("setInFirstFreeSlot places player in first slot")
        void setInFirstFreeSlotPlacesPlayerInFirstSlot() throws GameException {
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            PlayerInterface player = mock(PlayerInterface.class);

            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(player);

            assertSame(slotA, assignedSlot);
            assertSame(player, slotA.getPlayer());
            assertFalse(slotB.isBusy());
        }

        @Test
        @DisplayName("setInFirstFreeSlot skips busy slots")
        void setInFirstFreeSlotSkipsBusySlots() throws GameException {
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);

            PlayerInterface alreadyPlacedPlayer = mock(PlayerInterface.class);
            PlayerInterface newPlayer = mock(PlayerInterface.class);

            slotA.setPlayer(alreadyPlacedPlayer);

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(newPlayer);

            assertSame(slotB, assignedSlot);
            assertSame(alreadyPlacedPlayer, slotA.getPlayer());
            assertSame(newPlayer, slotB.getPlayer());
        }

        @Test
        @DisplayName("setInFirstFreeSlot throws when no slot is available")
        void setInFirstFreeSlotThrowsWhenNoSlotIsAvailable() throws GameException {
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1)));

            tile.setInFirstFreeSlot(mock(PlayerInterface.class));

            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.setInFirstFreeSlot(mock(PlayerInterface.class))
            );

            assertEquals("No free slot available in TurnOrderTile", exception.getMessage());
        }

        @Test
        @DisplayName("setInFirstFreeSlot throws when tile has no slots")
        void setInFirstFreeSlotThrowsWhenTileHasNoSlots() {
            TurnOrderTile tile = new TurnOrderTile(List.of());

            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.setInFirstFreeSlot(mock(PlayerInterface.class))
            );

            assertEquals("No free slot available in TurnOrderTile", exception.getMessage());
        }

        @Test
        @DisplayName("getOrder returns occupied players in slot order")
        void getOrderReturnsPlayersInSlotOrder() {
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            TurnOrderSlot slotC = slot(3);

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            slotC.setPlayer(secondPlayer);
            slotA.setPlayer(firstPlayer);

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB, slotC));

            assertEquals(List.of(firstPlayer, secondPlayer), tile.getOrder());
        }

        @Test
        @DisplayName("getOrder returns empty list when no slot is busy")
        void getOrderReturnsEmptyListWhenNoSlotIsBusy() {
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));

            assertTrue(tile.getOrder().isEmpty());
        }

        @Test
        @DisplayName("getSlotByPlayer returns occupied slot containing requested player")
        void getSlotByPlayerReturnsMatchingSlot() throws GameException {
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            PlayerInterface player = mock(PlayerInterface.class);

            slotB.setPlayer(player);

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            assertSame(slotB, tile.getSlotByPlayer(player));
        }

        @Test
        @DisplayName("getSlotByPlayer ignores free slots")
        void getSlotByPlayerIgnoresFreeSlots() {
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));
            PlayerInterface missingPlayer = mock(PlayerInterface.class);

            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.getSlotByPlayer(missingPlayer)
            );

            assertTrue(exception.getMessage().contains("No slot found for Player"));
        }

        @Test
        @DisplayName("getSlotByPlayer throws when player is not in any slot")
        void getSlotByPlayerThrowsWhenPlayerIsMissing() {
            TurnOrderSlot slotA = slot(1);
            PlayerInterface placedPlayer = mock(PlayerInterface.class);
            PlayerInterface missingPlayer = mock(PlayerInterface.class);

            slotA.setPlayer(placedPlayer);

            TurnOrderTile tile = new TurnOrderTile(List.of(slotA));

            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.getSlotByPlayer(missingPlayer)
            );

            assertTrue(exception.getMessage().contains("No slot found for Player"));
        }

        @Test
        @DisplayName("copy returns tile with copied free slots")
        void copyReturnsFreshTileWithCopiedFreeSlots() throws GameException {
            TurnOrderSlot slotA = new TurnOrderSlot(1, 0, 2);
            TurnOrderSlot slotB = new TurnOrderSlot(2, 1, 3);

            TurnOrderTile original = new TurnOrderTile(List.of(slotA, slotB));
            original.setInFirstFreeSlot(mock(PlayerInterface.class));

            TurnOrderTileInterface copy = original.copy();

            assertNotSame(original, copy);
            assertTrue(copy.areAllSlotsFree());

            assertEquals(2, copy.getSlots().size());

            assertEquals(1, copy.getSlots().get(0).getPosition());
            assertEquals(0, copy.getSlots().get(0).getHam());
            assertEquals(2, copy.getSlots().get(0).getPP());

            assertEquals(2, copy.getSlots().get(1).getPosition());
            assertEquals(1, copy.getSlots().get(1).getHam());
            assertEquals(3, copy.getSlots().get(1).getPP());

            assertNotSame(original.getSlots().get(0), copy.getSlots().get(0));
            assertNotSame(original.getSlots().get(1), copy.getSlots().get(1));
        }
    }

    @Nested
    @DisplayName("Integration tests with TurnOrderSlot")
    class IntegrationTests {

        @Test
        @DisplayName("Players are assigned progressively to real slots and order follows slot order")
        void playersAreAssignedProgressivelyAndOrderFollowsSlots() throws GameException {
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 1, 1);
            TurnOrderSlot thirdSlot = new TurnOrderSlot(3, 0, 2);

            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot, thirdSlot));

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            PlayerInterface thirdPlayer = mock(PlayerInterface.class);

            TurnOrderSlotInterface assignedFirst = tile.setInFirstFreeSlot(firstPlayer);
            TurnOrderSlotInterface assignedSecond = tile.setInFirstFreeSlot(secondPlayer);
            TurnOrderSlotInterface assignedThird = tile.setInFirstFreeSlot(thirdPlayer);

            assertSame(firstSlot, assignedFirst);
            assertSame(secondSlot, assignedSecond);
            assertSame(thirdSlot, assignedThird);

            assertEquals(List.of(firstPlayer, secondPlayer, thirdPlayer), tile.getOrder());
            assertFalse(tile.areAllSlotsFree());

            assertSame(firstSlot, tile.getSlotByPlayer(firstPlayer));
            assertSame(secondSlot, tile.getSlotByPlayer(secondPlayer));
            assertSame(thirdSlot, tile.getSlotByPlayer(thirdPlayer));
        }

        @Test
        @DisplayName("Clearing a real slot updates order and free-state behavior")
        void clearingRealSlotUpdatesTileBehavior() throws GameException {
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 0, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 0, 0);

            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot));

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            tile.setInFirstFreeSlot(firstPlayer);
            tile.setInFirstFreeSlot(secondPlayer);

            assertEquals(List.of(firstPlayer, secondPlayer), tile.getOrder());

            firstSlot.clearOrderSlot();

            assertEquals(List.of(secondPlayer), tile.getOrder());
            assertSame(firstSlot, tile.setInFirstFreeSlot(firstPlayer));
            assertEquals(List.of(firstPlayer, secondPlayer), tile.getOrder());
        }

        @Test
        @DisplayName("Copied tile does not share slot state with original tile")
        void copiedTileDoesNotShareSlotStateWithOriginal() throws GameException {
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 0, 3);

            TurnOrderTile original = new TurnOrderTile(List.of(firstSlot, secondSlot));

            PlayerInterface originalPlayer = mock(PlayerInterface.class);
            original.setInFirstFreeSlot(originalPlayer);

            TurnOrderTileInterface copy = original.copy();

            PlayerInterface copyPlayer = mock(PlayerInterface.class);
            TurnOrderSlotInterface copiedAssignedSlot = copy.setInFirstFreeSlot(copyPlayer);

            assertEquals(List.of(originalPlayer), original.getOrder());
            assertEquals(List.of(copyPlayer), copy.getOrder());

            assertEquals(1, copiedAssignedSlot.getPosition());
            assertNotSame(original.getSlots().get(0), copy.getSlots().get(0));
            assertNotSame(original.getSlots().get(1), copy.getSlots().get(1));
        }

        @Test
        @DisplayName("Rewards remain associated with their real slot after assignment")
        void rewardsRemainAssociatedWithAssignedSlot() throws GameException {
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 5);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 1, 3);

            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot));

            PlayerInterface player = mock(PlayerInterface.class);

            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(player);

            assertSame(firstSlot, assignedSlot);
            assertEquals(2, assignedSlot.getHam());
            assertEquals(5, assignedSlot.getPP());
            assertSame(player, assignedSlot.getPlayer());
        }
    }
}