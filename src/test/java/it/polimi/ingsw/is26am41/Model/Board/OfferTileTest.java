package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Test suite for {@link OfferTile}.
 *
 * <p>Verifies the tile's responsibilities: correct initialization of its fixed
 * configuration and pick counters, player placement/removal, pick-counter
 * decrement and reset mechanics that drive the {@code isDone()} state, and the
 * defensive nature of {@link OfferTile#copy()}.</p>
 */
class OfferTileTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        /**
         * Verifies that the {@link OfferTile} constructor stores all fixed
         * configuration values, starts free with no assigned player, and
         * initializes the remaining-pick counters from the arrow counts.
         *
         * <p>Component under test: {@code OfferTile} constructor — initial state setup.</p>
         */
        @Test
        @DisplayName("constructor — initializes fixed values, free state and remaining picks")
        void constructorInitializesTileCorrectly() {
            // Arrange & Act
            OfferTile tile = new OfferTile('A', true, 2, 1, 3);

            // Assert
            assertEquals('A', tile.getId());
            assertTrue(tile.isHam());
            assertEquals(2, tile.getNumUpArrows());
            assertEquals(1, tile.getNumDownArrows());
            assertEquals(3, tile.getMinPlayers());

            assertFalse(tile.isBusy());
            assertNull(tile.getPlayer());

            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        /**
         * Verifies that a tile constructed with zero upper and lower arrow
         * counts is immediately marked as done, since both pick counters
         * start at zero.
         *
         * <p>Component under test: {@code OfferTile} constructor — done-state
         * derivation from zero-valued pick counters.</p>
         */
        @Test
        @DisplayName("constructor — tile with zero upper and lower picks is immediately done")
        void zeroPickTileIsImmediatelyDone() {
            // Arrange & Act
            OfferTile tile = new OfferTile('Z', false, 0, 0, 2);

            // Assert
            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertTrue(tile.isDone());
        }
    }

    @Nested
    @DisplayName("Player placement")
    class PlayerPlacementTest {

        /**
         * Verifies that {@link OfferTile#setPlayer(PlayerInterface)} stores the
         * given player and marks the tile as busy.
         *
         * <p>Component under test: {@code OfferTile} — player assignment.</p>
         */
        @Test
        @DisplayName("setPlayer — stores player and marks tile as busy")
        void setPlayerOccupiesTile() {
            // Arrange
            OfferTile tile = new OfferTile('B', false, 1, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);

            // Act
            tile.setPlayer(player);

            // Assert
            assertTrue(tile.isBusy());
            assertSame(player, tile.getPlayer());
        }

        /**
         * Verifies that calling {@link OfferTile#setPlayer(PlayerInterface)} a
         * second time replaces the previously assigned player.
         *
         * <p>Component under test: {@code OfferTile} — player replacement.</p>
         */
        @Test
        @DisplayName("setPlayer — can replace the current player")
        void setPlayerReplacesCurrentPlayer() {
            // Arrange
            OfferTile tile = new OfferTile('C', false, 1, 1, 2);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            // Act
            tile.setPlayer(firstPlayer);
            tile.setPlayer(secondPlayer);

            // Assert
            assertTrue(tile.isBusy());
            assertSame(secondPlayer, tile.getPlayer());
        }

        /**
         * Verifies that {@link OfferTile#clearOfferTile()} removes the assigned
         * player and frees a previously occupied tile.
         *
         * <p>Component under test: {@code OfferTile} — player removal.</p>
         */
        @Test
        @DisplayName("clearOfferTile — removes player and frees tile")
        void clearOfferTileFreesTile() {
            // Arrange
            OfferTile tile = new OfferTile('D', true, 1, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);
            tile.setPlayer(player);

            // Act
            tile.clearOfferTile();

            // Assert
            assertFalse(tile.isBusy());
            assertNull(tile.getPlayer());
        }

        /**
         * Verifies that calling {@link OfferTile#clearOfferTile()} on a tile
         * that is already free leaves it free, with no assigned player.
         *
         * <p>Component under test: {@code OfferTile} — clearing an already-free tile.</p>
         */
        @Test
        @DisplayName("clearOfferTile — on already free tile keeps tile free")
        void clearOfferTileOnFreeTileKeepsTileFree() {
            // Arrange
            OfferTile tile = new OfferTile('E', false, 1, 1, 2);

            // Act
            tile.clearOfferTile();

            // Assert
            assertFalse(tile.isBusy());
            assertNull(tile.getPlayer());
        }
    }

    @Nested
    @DisplayName("Pick counters")
    class PickCounterTest {

        /**
         * Verifies that {@link OfferTile#registerPick(boolean)} called with
         * {@code true} decreases only the upper remaining-pick counter.
         *
         * <p>Component under test: {@code OfferTile} — upper pick registration.</p>
         */
        @Test
        @DisplayName("registerPick — decreases upper remaining picks")
        void registerPickDecreasesUpperRemainingPicks() {
            // Arrange
            OfferTile tile = new OfferTile('F', false, 2, 1, 2);

            // Act
            tile.registerPick(true);

            // Assert
            assertEquals(1, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        /**
         * Verifies that {@link OfferTile#registerPick(boolean)} called with
         * {@code false} decreases only the lower remaining-pick counter.
         *
         * <p>Component under test: {@code OfferTile} — lower pick registration.</p>
         */
        @Test
        @DisplayName("registerPick — decreases lower remaining picks")
        void registerPickDecreasesLowerRemainingPicks() {
            // Arrange
            OfferTile tile = new OfferTile('G', false, 2, 2, 2);

            // Act
            tile.registerPick(false);

            // Assert
            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        /**
         * Verifies that {@link OfferTile#isDone()} becomes {@code true} only
         * once both the upper and lower remaining-pick counters reach zero.
         *
         * <p>Component under test: {@code OfferTile} — done-state derivation
         * from both pick counters.</p>
         */
        @Test
        @DisplayName("isDone — becomes true when both remaining pick counters reach zero")
        void tileBecomesDoneWhenBothCountersReachZero() {
            // Arrange
            OfferTile tile = new OfferTile('H', false, 1, 1, 2);

            // Act & Assert
            tile.registerPick(true);
            assertFalse(tile.isDone());

            tile.registerPick(false);
            assertTrue(tile.isDone());

            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
        }

        /**
         * Verifies that {@link OfferTile#clearRemainingPicks(boolean)} called
         * with {@code true} clears only the upper counter, leaving the lower
         * counter untouched.
         *
         * <p>Component under test: {@code OfferTile} — selective upper counter clearing.</p>
         */
        @Test
        @DisplayName("clearRemainingPicks — clears only upper counter")
        void clearRemainingPicksClearsOnlyUpperCounter() {
            // Arrange
            OfferTile tile = new OfferTile('I', false, 2, 3, 2);

            // Act
            tile.clearRemainingPicks(true);

            // Assert
            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(3, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        /**
         * Verifies that {@link OfferTile#clearRemainingPicks(boolean)} called
         * with {@code false} clears only the lower counter, leaving the upper
         * counter untouched.
         *
         * <p>Component under test: {@code OfferTile} — selective lower counter clearing.</p>
         */
        @Test
        @DisplayName("clearRemainingPicks — clears only lower counter")
        void clearRemainingPicksClearsOnlyLowerCounter() {
            // Arrange
            OfferTile tile = new OfferTile('J', false, 2, 3, 2);

            // Act
            tile.clearRemainingPicks(false);

            // Assert
            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        /**
         * Verifies that clearing both the upper and lower counters via
         * {@link OfferTile#clearRemainingPicks(boolean)} makes the tile done.
         *
         * <p>Component under test: {@code OfferTile} — done-state after clearing both counters.</p>
         */
        @Test
        @DisplayName("clearRemainingPicks — clearing both counters makes tile done")
        void clearBothCountersMakesTileDone() {
            // Arrange
            OfferTile tile = new OfferTile('K', false, 2, 3, 2);

            // Act
            tile.clearRemainingPicks(true);
            tile.clearRemainingPicks(false);

            // Assert
            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertTrue(tile.isDone());
        }

        /**
         * Verifies that {@link OfferTile#initPicks()} restores both remaining-pick
         * counters to their original arrow-based values, regardless of prior
         * registrations or clears.
         *
         * <p>Component under test: {@code OfferTile} — pick counter reinitialization.</p>
         */
        @Test
        @DisplayName("initPicks — restores remaining picks to original arrow values")
        void initPicksRestoresOriginalCounters() {
            // Arrange
            OfferTile tile = new OfferTile('L', true, 2, 1, 4);
            tile.registerPick(true);
            tile.clearRemainingPicks(false);

            assertEquals(1, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));

            // Act
            tile.initPicks();

            // Assert
            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }
    }

    @Nested
    @DisplayName("Copy")
    class CopyTest {

        /**
         * Verifies that {@link OfferTile#copy()} returns a distinct instance
         * that preserves the original's fixed configuration but resets player
         * assignment, busy state, and pick counters.
         *
         * <p>Component under test: {@code OfferTile} — defensive copy semantics.</p>
         */
        @Test
        @DisplayName("copy — returns a free tile with same configuration and reset picks")
        void copyReturnsFreshTileWithSameConfigurationAndResetPicks() {
            // Arrange
            OfferTile original = new OfferTile('M', true, 2, 1, 3);
            PlayerInterface player = mock(PlayerInterface.class);
            original.setPlayer(player);
            original.registerPick(true);
            original.registerPick(false);

            // Act
            OfferTileInterface copy = original.copy();

            // Assert
            assertNotSame(original, copy);

            assertEquals('M', copy.getId());
            assertTrue(copy.isHam());
            assertEquals(2, copy.getNumUpArrows());
            assertEquals(1, copy.getNumDownArrows());
            assertEquals(3, copy.getMinPlayers());

            assertFalse(copy.isBusy());
            assertNull(copy.getPlayer());

            assertEquals(2, copy.getRemainingPicks(true));
            assertEquals(1, copy.getRemainingPicks(false));
            assertFalse(copy.isDone());
        }
    }
}