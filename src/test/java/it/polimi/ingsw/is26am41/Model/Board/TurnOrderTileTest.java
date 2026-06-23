package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Test suite for {@link TurnOrderTile}.
 *
 * <p>Verifies the tile's responsibilities as an ordered collection of
 * {@link TurnOrderSlot}s: order preservation, free-slot detection, progressive
 * player assignment via {@code setInFirstFreeSlot}, player-order derivation,
 * player-based lookup with correct exception handling, and the defensive
 * nature of {@link TurnOrderTile#copy()}. Includes both isolated unit tests
 * and integration tests exercising real {@link TurnOrderSlot} instances.</p>
 */
class TurnOrderTileTest {

    /**
     * Creates a minimal {@link TurnOrderSlot} with the given position and no
     * rewards, useful for tests that only care about slot identity and
     * occupation state.
     *
     * @param position the position to assign to the slot
     * @return a free slot with zero ham and zero PP reward
     */
    private TurnOrderSlot slot(int position) {
        return new TurnOrderSlot(position, 0, 0);
    }

    @Nested
    @DisplayName("Unit tests")
    class UnitTests {

        /**
         * Verifies that {@link TurnOrderTile#getSlots()} returns the slots in
         * the exact order they were supplied to the constructor.
         *
         * <p>Component under test: {@code TurnOrderTile} — slot order preservation.</p>
         */
        @Test
        @DisplayName("getSlots — returns slots in original order")
        void getSlotsReturnsOriginalSlots() {
            // Arrange
            TurnOrderSlot slotA = new TurnOrderSlot(1, 0, 2);
            TurnOrderSlot slotB = new TurnOrderSlot(2, 1, 3);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            // Act
            List<TurnOrderSlotInterface> result = tile.getSlots();

            // Assert
            assertEquals(List.of(slotA, slotB), result);
        }

        /**
         * Verifies that {@link TurnOrderTile#areAllSlotsFree()} returns
         * {@code true} when none of the tile's slots is occupied.
         *
         * <p>Component under test: {@code TurnOrderTile} — all-slots-free check
         * with no busy slots.</p>
         */
        @Test
        @DisplayName("areAllSlotsFree — returns true when no slot is busy")
        void areAllSlotsFreeReturnsTrueWhenNoSlotIsBusy() {
            // Arrange
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));

            // Act
            boolean result = tile.areAllSlotsFree();

            // Assert
            assertTrue(result);
        }

        /**
         * Verifies that {@link TurnOrderTile#areAllSlotsFree()} returns
         * {@code false} when at least one slot is occupied.
         *
         * <p>Component under test: {@code TurnOrderTile} — all-slots-free check
         * with one busy slot.</p>
         */
        @Test
        @DisplayName("areAllSlotsFree — returns false when at least one slot is busy")
        void areAllSlotsFreeReturnsFalseWhenOneSlotIsBusy() {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            slotB.setPlayer(mock(PlayerInterface.class));
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            // Act
            boolean result = tile.areAllSlotsFree();

            // Assert
            assertFalse(result);
        }

        /**
         * Verifies that {@link TurnOrderTile#setInFirstFreeSlot(PlayerInterface)}
         * places the player in the first slot when the tile is entirely free.
         *
         * <p>Component under test: {@code TurnOrderTile} — first-free-slot
         * assignment on an empty tile.</p>
         */
        @Test
        @DisplayName("setInFirstFreeSlot — places player in first slot")
        void setInFirstFreeSlotPlacesPlayerInFirstSlot() throws GameException {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));
            PlayerInterface player = mock(PlayerInterface.class);

            // Act
            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(player);

            // Assert
            assertSame(slotA, assignedSlot);
            assertSame(player, slotA.getPlayer());
            assertFalse(slotB.isBusy());
        }

        /**
         * Verifies that {@link TurnOrderTile#setInFirstFreeSlot(PlayerInterface)}
         * skips slots that are already occupied and assigns the player to the
         * next free one.
         *
         * <p>Component under test: {@code TurnOrderTile} — first-free-slot
         * assignment skipping busy slots.</p>
         */
        @Test
        @DisplayName("setInFirstFreeSlot — skips busy slots")
        void setInFirstFreeSlotSkipsBusySlots() throws GameException {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            PlayerInterface alreadyPlacedPlayer = mock(PlayerInterface.class);
            PlayerInterface newPlayer = mock(PlayerInterface.class);
            slotA.setPlayer(alreadyPlacedPlayer);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            // Act
            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(newPlayer);

            // Assert
            assertSame(slotB, assignedSlot);
            assertSame(alreadyPlacedPlayer, slotA.getPlayer());
            assertSame(newPlayer, slotB.getPlayer());
        }

        /**
         * Verifies that {@link TurnOrderTile#setInFirstFreeSlot(PlayerInterface)}
         * throws a {@link GameException} when every slot on the tile is already
         * occupied.
         *
         * <p>Component under test: {@code TurnOrderTile} — first-free-slot
         * assignment failure when no slot is available.</p>
         */
        @Test
        @DisplayName("setInFirstFreeSlot — throws when no slot is available")
        void setInFirstFreeSlotThrowsWhenNoSlotIsAvailable() throws GameException {
            // Arrange
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1)));
            tile.setInFirstFreeSlot(mock(PlayerInterface.class));

            // Act
            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.setInFirstFreeSlot(mock(PlayerInterface.class))
            );

            // Assert
            assertEquals("No free slot available in TurnOrderTile", exception.getMessage());
        }

        /**
         * Verifies that {@link TurnOrderTile#setInFirstFreeSlot(PlayerInterface)}
         * throws a {@link GameException} when the tile has no slots at all.
         *
         * <p>Component under test: {@code TurnOrderTile} — first-free-slot
         * assignment on a tile with an empty slot list.</p>
         */
        @Test
        @DisplayName("setInFirstFreeSlot — throws when tile has no slots")
        void setInFirstFreeSlotThrowsWhenTileHasNoSlots() {
            // Arrange
            TurnOrderTile tile = new TurnOrderTile(List.of());

            // Act
            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.setInFirstFreeSlot(mock(PlayerInterface.class))
            );

            // Assert
            assertEquals("No free slot available in TurnOrderTile", exception.getMessage());
        }

        /**
         * Verifies that {@link TurnOrderTile#getOrder()} returns the players
         * occupying busy slots in slot order, skipping free slots.
         *
         * <p>Component under test: {@code TurnOrderTile} — player order derivation.</p>
         */
        @Test
        @DisplayName("getOrder — returns occupied players in slot order")
        void getOrderReturnsPlayersInSlotOrder() {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            TurnOrderSlot slotC = slot(3);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            slotC.setPlayer(secondPlayer);
            slotA.setPlayer(firstPlayer);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB, slotC));

            // Act
            List<PlayerInterface> result = tile.getOrder();

            // Assert
            assertEquals(List.of(firstPlayer, secondPlayer), result);
        }

        /**
         * Verifies that {@link TurnOrderTile#getOrder()} returns an empty list
         * when no slot on the tile is occupied.
         *
         * <p>Component under test: {@code TurnOrderTile} — player order with no busy slots.</p>
         */
        @Test
        @DisplayName("getOrder — returns empty list when no slot is busy")
        void getOrderReturnsEmptyListWhenNoSlotIsBusy() {
            // Arrange
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));

            // Act
            List<PlayerInterface> result = tile.getOrder();

            // Assert
            assertTrue(result.isEmpty());
        }

        /**
         * Verifies that {@link TurnOrderTile#getSlotByPlayer(PlayerInterface)}
         * returns the slot occupied by the requested player.
         *
         * <p>Component under test: {@code TurnOrderTile} — player-based slot lookup.</p>
         */
        @Test
        @DisplayName("getSlotByPlayer — returns occupied slot containing requested player")
        void getSlotByPlayerReturnsMatchingSlot() throws GameException {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            TurnOrderSlot slotB = slot(2);
            PlayerInterface player = mock(PlayerInterface.class);
            slotB.setPlayer(player);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA, slotB));

            // Act
            TurnOrderSlotInterface result = tile.getSlotByPlayer(player);

            // Assert
            assertSame(slotB, result);
        }

        /**
         * Verifies that {@link TurnOrderTile#getSlotByPlayer(PlayerInterface)}
         * ignores free slots and throws a {@link GameException} when the
         * requested player is not found on any occupied slot.
         *
         * <p>Component under test: {@code TurnOrderTile} — player-based lookup
         * with only free slots present.</p>
         */
        @Test
        @DisplayName("getSlotByPlayer — ignores free slots")
        void getSlotByPlayerIgnoresFreeSlots() {
            // Arrange
            TurnOrderTile tile = new TurnOrderTile(List.of(slot(1), slot(2)));
            PlayerInterface missingPlayer = mock(PlayerInterface.class);

            // Act
            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.getSlotByPlayer(missingPlayer)
            );

            // Assert
            assertTrue(exception.getMessage().contains("No slot found for Player"));
        }

        /**
         * Verifies that {@link TurnOrderTile#getSlotByPlayer(PlayerInterface)}
         * throws a {@link GameException} when the requested player is not
         * present in any slot, even if other players are.
         *
         * <p>Component under test: {@code TurnOrderTile} — player-based lookup failure handling.</p>
         */
        @Test
        @DisplayName("getSlotByPlayer — throws when player is not in any slot")
        void getSlotByPlayerThrowsWhenPlayerIsMissing() {
            // Arrange
            TurnOrderSlot slotA = slot(1);
            PlayerInterface placedPlayer = mock(PlayerInterface.class);
            PlayerInterface missingPlayer = mock(PlayerInterface.class);
            slotA.setPlayer(placedPlayer);
            TurnOrderTile tile = new TurnOrderTile(List.of(slotA));

            // Act
            GameException exception = assertThrows(
                    GameException.class,
                    () -> tile.getSlotByPlayer(missingPlayer)
            );

            // Assert
            assertTrue(exception.getMessage().contains("No slot found for Player"));
        }

        /**
         * Verifies that {@link TurnOrderTile#copy()} returns a distinct tile
         * whose slots are independent copies preserving position and reward
         * values, all reset to a free state regardless of the original's
         * occupation at copy time.
         *
         * <p>Component under test: {@code TurnOrderTile} — defensive copy
         * semantics, including per-slot copying.</p>
         */
        @Test
        @DisplayName("copy — returns tile with copied free slots")
        void copyReturnsFreshTileWithCopiedFreeSlots() throws GameException {
            // Arrange
            TurnOrderSlot slotA = new TurnOrderSlot(1, 0, 2);
            TurnOrderSlot slotB = new TurnOrderSlot(2, 1, 3);
            TurnOrderTile original = new TurnOrderTile(List.of(slotA, slotB));
            original.setInFirstFreeSlot(mock(PlayerInterface.class));

            // Act
            TurnOrderTileInterface copy = original.copy();

            // Assert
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

        /**
         * Verifies that players are assigned progressively to real
         * {@link TurnOrderSlot} instances in slot order, and that the
         * resulting player order and busy state are consistent with the
         * assignments performed.
         *
         * <p>Component under test: {@code TurnOrderTile} integrated with
         * {@code TurnOrderSlot} — progressive assignment and order consistency.</p>
         */
        @Test
        @DisplayName("Players are assigned progressively to real slots and order follows slot order")
        void playersAreAssignedProgressivelyAndOrderFollowsSlots() throws GameException {
            // Arrange
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 1, 1);
            TurnOrderSlot thirdSlot = new TurnOrderSlot(3, 0, 2);
            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot, thirdSlot));
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            PlayerInterface thirdPlayer = mock(PlayerInterface.class);

            // Act
            TurnOrderSlotInterface assignedFirst = tile.setInFirstFreeSlot(firstPlayer);
            TurnOrderSlotInterface assignedSecond = tile.setInFirstFreeSlot(secondPlayer);
            TurnOrderSlotInterface assignedThird = tile.setInFirstFreeSlot(thirdPlayer);

            // Assert
            assertSame(firstSlot, assignedFirst);
            assertSame(secondSlot, assignedSecond);
            assertSame(thirdSlot, assignedThird);

            assertEquals(List.of(firstPlayer, secondPlayer, thirdPlayer), tile.getOrder());
            assertFalse(tile.areAllSlotsFree());

            assertSame(firstSlot, tile.getSlotByPlayer(firstPlayer));
            assertSame(secondSlot, tile.getSlotByPlayer(secondPlayer));
            assertSame(thirdSlot, tile.getSlotByPlayer(thirdPlayer));
        }

        /**
         * Verifies that clearing a real slot directly via
         * {@link TurnOrderSlot#clearOrderSlot()} is reflected by the tile's
         * player order, and that the freed slot becomes available again for
         * {@link TurnOrderTile#setInFirstFreeSlot(PlayerInterface)}.
         *
         * <p>Component under test: {@code TurnOrderTile} integrated with
         * {@code TurnOrderSlot} — live propagation of slot state changes.</p>
         */
        @Test
        @DisplayName("Clearing a real slot updates order and free-state behavior")
        void clearingRealSlotUpdatesTileBehavior() throws GameException {
            // Arrange
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 0, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 0, 0);
            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot));
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            tile.setInFirstFreeSlot(firstPlayer);
            tile.setInFirstFreeSlot(secondPlayer);

            assertEquals(List.of(firstPlayer, secondPlayer), tile.getOrder());

            // Act
            firstSlot.clearOrderSlot();

            // Assert
            assertEquals(List.of(secondPlayer), tile.getOrder());
            assertSame(firstSlot, tile.setInFirstFreeSlot(firstPlayer));
            assertEquals(List.of(firstPlayer, secondPlayer), tile.getOrder());
        }

        /**
         * Verifies that a tile obtained via {@link TurnOrderTile#copy()} does
         * not share slot state with the original tile: assigning players on
         * one does not affect the order or slot identity of the other.
         *
         * <p>Component under test: {@code TurnOrderTile} integrated with
         * {@code TurnOrderSlot} — state isolation between original and copy.</p>
         */
        @Test
        @DisplayName("Copied tile does not share slot state with original tile")
        void copiedTileDoesNotShareSlotStateWithOriginal() throws GameException {
            // Arrange
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 0);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 0, 3);
            TurnOrderTile original = new TurnOrderTile(List.of(firstSlot, secondSlot));
            PlayerInterface originalPlayer = mock(PlayerInterface.class);
            original.setInFirstFreeSlot(originalPlayer);
            TurnOrderTileInterface copy = original.copy();
            PlayerInterface copyPlayer = mock(PlayerInterface.class);

            // Act
            TurnOrderSlotInterface copiedAssignedSlot = copy.setInFirstFreeSlot(copyPlayer);

            // Assert
            assertEquals(List.of(originalPlayer), original.getOrder());
            assertEquals(List.of(copyPlayer), copy.getOrder());

            assertEquals(1, copiedAssignedSlot.getPosition());
            assertNotSame(original.getSlots().get(0), copy.getSlots().get(0));
            assertNotSame(original.getSlots().get(1), copy.getSlots().get(1));
        }

        /**
         * Verifies that the ham and PP rewards stay correctly associated with
         * the real slot a player is assigned to, confirming that reward data
         * travels with the slot rather than with assignment order alone.
         *
         * <p>Component under test: {@code TurnOrderTile} integrated with
         * {@code TurnOrderSlot} — reward-to-slot association after assignment.</p>
         */
        @Test
        @DisplayName("Rewards remain associated with their real slot after assignment")
        void rewardsRemainAssociatedWithAssignedSlot() throws GameException {
            // Arrange
            TurnOrderSlot firstSlot = new TurnOrderSlot(1, 2, 5);
            TurnOrderSlot secondSlot = new TurnOrderSlot(2, 1, 3);
            TurnOrderTile tile = new TurnOrderTile(List.of(firstSlot, secondSlot));
            PlayerInterface player = mock(PlayerInterface.class);

            // Act
            TurnOrderSlotInterface assignedSlot = tile.setInFirstFreeSlot(player);

            // Assert
            assertSame(firstSlot, assignedSlot);
            assertEquals(2, assignedSlot.getHam());
            assertEquals(5, assignedSlot.getPP());
            assertSame(player, assignedSlot.getPlayer());
        }
    }
}