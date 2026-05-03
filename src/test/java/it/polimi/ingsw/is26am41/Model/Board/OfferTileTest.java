package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class OfferTileTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes fixed values, free state and remaining picks")
        void constructorInitializesTileCorrectly() {
            OfferTile tile = new OfferTile('A', true, 2, 1, 3);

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

        @Test
        @DisplayName("Tile with zero upper and lower picks is immediately done")
        void zeroPickTileIsImmediatelyDone() {
            OfferTile tile = new OfferTile('Z', false, 0, 0, 2);

            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertTrue(tile.isDone());
        }
    }

    @Nested
    @DisplayName("Player placement")
    class PlayerPlacementTest {

        @Test
        @DisplayName("setPlayer stores player and marks tile as busy")
        void setPlayerOccupiesTile() {
            OfferTile tile = new OfferTile('B', false, 1, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);

            tile.setPlayer(player);

            assertTrue(tile.isBusy());
            assertSame(player, tile.getPlayer());
        }

        @Test
        @DisplayName("setPlayer can replace the current player")
        void setPlayerReplacesCurrentPlayer() {
            OfferTile tile = new OfferTile('C', false, 1, 1, 2);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            tile.setPlayer(firstPlayer);
            tile.setPlayer(secondPlayer);

            assertTrue(tile.isBusy());
            assertSame(secondPlayer, tile.getPlayer());
        }

        @Test
        @DisplayName("clearOfferTile removes player and frees tile")
        void clearOfferTileFreesTile() {
            OfferTile tile = new OfferTile('D', true, 1, 1, 2);
            PlayerInterface player = mock(PlayerInterface.class);

            tile.setPlayer(player);
            tile.clearOfferTile();

            assertFalse(tile.isBusy());
            assertNull(tile.getPlayer());
        }

        @Test
        @DisplayName("clearOfferTile on already free tile keeps tile free")
        void clearOfferTileOnFreeTileKeepsTileFree() {
            OfferTile tile = new OfferTile('E', false, 1, 1, 2);

            tile.clearOfferTile();

            assertFalse(tile.isBusy());
            assertNull(tile.getPlayer());
        }
    }

    @Nested
    @DisplayName("Pick counters")
    class PickCounterTest {

        @Test
        @DisplayName("registerPick decreases upper remaining picks")
        void registerPickDecreasesUpperRemainingPicks() {
            OfferTile tile = new OfferTile('F', false, 2, 1, 2);

            tile.registerPick(true);

            assertEquals(1, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        @Test
        @DisplayName("registerPick decreases lower remaining picks")
        void registerPickDecreasesLowerRemainingPicks() {
            OfferTile tile = new OfferTile('G', false, 2, 2, 2);

            tile.registerPick(false);

            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        @Test
        @DisplayName("Tile becomes done when both remaining pick counters reach zero")
        void tileBecomesDoneWhenBothCountersReachZero() {
            OfferTile tile = new OfferTile('H', false, 1, 1, 2);

            tile.registerPick(true);
            assertFalse(tile.isDone());

            tile.registerPick(false);
            assertTrue(tile.isDone());

            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
        }

        @Test
        @DisplayName("clearRemainingPicks clears only upper counter")
        void clearRemainingPicksClearsOnlyUpperCounter() {
            OfferTile tile = new OfferTile('I', false, 2, 3, 2);

            tile.clearRemainingPicks(true);

            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(3, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks clears only lower counter")
        void clearRemainingPicksClearsOnlyLowerCounter() {
            OfferTile tile = new OfferTile('J', false, 2, 3, 2);

            tile.clearRemainingPicks(false);

            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks on both counters makes tile done")
        void clearBothCountersMakesTileDone() {
            OfferTile tile = new OfferTile('K', false, 2, 3, 2);

            tile.clearRemainingPicks(true);
            tile.clearRemainingPicks(false);

            assertEquals(0, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));
            assertTrue(tile.isDone());
        }

        @Test
        @DisplayName("initPicks restores remaining picks to original arrow values")
        void initPicksRestoresOriginalCounters() {
            OfferTile tile = new OfferTile('L', true, 2, 1, 4);

            tile.registerPick(true);
            tile.clearRemainingPicks(false);

            assertEquals(1, tile.getRemainingPicks(true));
            assertEquals(0, tile.getRemainingPicks(false));

            tile.initPicks();

            assertEquals(2, tile.getRemainingPicks(true));
            assertEquals(1, tile.getRemainingPicks(false));
            assertFalse(tile.isDone());
        }
    }

    @Nested
    @DisplayName("Copy")
    class CopyTest {

        @Test
        @DisplayName("copy returns a free tile with same configuration and reset picks")
        void copyReturnsFreshTileWithSameConfigurationAndResetPicks() {
            OfferTile original = new OfferTile('M', true, 2, 1, 3);
            PlayerInterface player = mock(PlayerInterface.class);

            original.setPlayer(player);
            original.registerPick(true);
            original.registerPick(false);

            OfferTileInterface copy = original.copy();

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