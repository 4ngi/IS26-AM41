package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Test suite for {@link TurnOrderSlot}.
 *
 * <p>Verifies the slot's responsibilities: correct initialization of its fixed
 * position and reward values, player placement/removal and the resulting busy
 * state, and the defensive nature of {@link TurnOrderSlot#copy()}.</p>
 */
class TurnOrderSlotTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that the {@link TurnOrderSlot} constructor stores the fixed
         * position and reward values, and starts free with no assigned player.
         *
         * <p>Component under test: {@code TurnOrderSlot} constructor — initial state setup.</p>
         */
        @Test
        @DisplayName("constructor — initializes fixed values and free state")
        void constructorInitializesSlotCorrectly() {
            // Arrange & Act
            TurnOrderSlot slot = new TurnOrderSlot(1, 2, 3);

            // Assert
            assertEquals(1, slot.getPosition());
            assertEquals(2, slot.getHam());
            assertEquals(3, slot.getPP());

            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }
    }

    @Nested
    @DisplayName("Player placement")
    class PlayerPlacementTest {

        /**
         * Verifies that {@link TurnOrderSlot#setPlayer(PlayerInterface)} stores
         * the given player and marks the slot as busy.
         *
         * <p>Component under test: {@code TurnOrderSlot} — player assignment.</p>
         */
        @Test
        @DisplayName("setPlayer — stores player and marks slot as busy")
        void setPlayerOccupiesSlot() {
            // Arrange
            TurnOrderSlot slot = new TurnOrderSlot(2, 0, 1);
            PlayerInterface player = mock(PlayerInterface.class);

            // Act
            slot.setPlayer(player);

            // Assert
            assertTrue(slot.isBusy());
            assertSame(player, slot.getPlayer());
        }

        /**
         * Verifies that calling {@link TurnOrderSlot#setPlayer(PlayerInterface)}
         * a second time replaces the previously assigned player.
         *
         * <p>Component under test: {@code TurnOrderSlot} — player replacement.</p>
         */
        @Test
        @DisplayName("setPlayer — can replace the current player")
        void setPlayerReplacesCurrentPlayer() {
            // Arrange
            TurnOrderSlot slot = new TurnOrderSlot(3, 1, 0);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            // Act
            slot.setPlayer(firstPlayer);
            slot.setPlayer(secondPlayer);

            // Assert
            assertTrue(slot.isBusy());
            assertSame(secondPlayer, slot.getPlayer());
        }

        /**
         * Verifies that {@link TurnOrderSlot#clearOrderSlot()} removes the
         * assigned player and frees a previously occupied slot.
         *
         * <p>Component under test: {@code TurnOrderSlot} — player removal.</p>
         */
        @Test
        @DisplayName("clearOrderSlot — removes player and frees slot")
        void clearOrderSlotFreesSlot() {
            // Arrange
            TurnOrderSlot slot = new TurnOrderSlot(4, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);
            slot.setPlayer(player);

            // Act
            slot.clearOrderSlot();

            // Assert
            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }

        /**
         * Verifies that calling {@link TurnOrderSlot#clearOrderSlot()} on a slot
         * that is already free leaves it free, with no assigned player.
         *
         * <p>Component under test: {@code TurnOrderSlot} — clearing an already-free slot.</p>
         */
        @Test
        @DisplayName("clearOrderSlot — on already free slot keeps slot free")
        void clearOrderSlotOnFreeSlotKeepsSlotFree() {
            // Arrange
            TurnOrderSlot slot = new TurnOrderSlot(5, 0, 0);

            // Act
            slot.clearOrderSlot();

            // Assert
            assertFalse(slot.isBusy());
            assertNull(slot.getPlayer());
        }
    }

    @Nested
    @DisplayName("Copy")
    class CopyTest {

        /**
         * Verifies that {@link TurnOrderSlot#copy()} returns a distinct instance
         * that preserves the original's fixed position and reward values but
         * resets player assignment and busy state.
         *
         * <p>Component under test: {@code TurnOrderSlot} — defensive copy semantics.</p>
         */
        @Test
        @DisplayName("copy — returns a free slot with same position and rewards")
        void copyReturnsFreshSlotWithSameConfiguration() {
            // Arrange
            TurnOrderSlot original = new TurnOrderSlot(6, 2, 5);
            PlayerInterface player = mock(PlayerInterface.class);
            original.setPlayer(player);

            // Act
            TurnOrderSlotInterface copy = original.copy();

            // Assert
            assertNotSame(original, copy);

            assertEquals(6, copy.getPosition());
            assertEquals(2, copy.getHam());
            assertEquals(5, copy.getPP());

            assertFalse(copy.isBusy());
            assertNull(copy.getPlayer());
        }
    }
}