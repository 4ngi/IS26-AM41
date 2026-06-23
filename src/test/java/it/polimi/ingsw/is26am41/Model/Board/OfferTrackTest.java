package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Test suite for {@link OfferTrack}.
 *
 * <p>Verifies the track's responsibilities as an ordered collection of
 * {@link OfferTile}s: order preservation, free-tile and busy-tile queries,
 * player-order derivation, id/player-based lookup with correct exception
 * handling, and pick-counter operations propagated to every tile. Includes
 * both isolated unit tests and integration tests exercising real
 * {@link OfferTile} instances.</p>
 */
class OfferTrackTest {

    /**
     * Creates a minimal {@link OfferTile} with the given id, useful for tests
     * that only care about tile identity and occupation state.
     *
     * @param id the character id to assign to the tile
     * @return a free, non-ham tile with one upper and one lower pick
     */
    private OfferTile tile(char id) {
        return new OfferTile(id, false, 1, 1, 2);
    }

    @Nested
    @DisplayName("Unit tests")
    class UnitTests {

        /**
         * Verifies that {@link OfferTrack#getTilesInOrder()} returns the tiles
         * in the exact order they were supplied to the constructor.
         *
         * <p>Component under test: {@code OfferTrack} — tile order preservation.</p>
         */
        @Test
        @DisplayName("getTilesInOrder — returns tiles in original order")
        void getTilesInOrderReturnsOriginalOrder() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');
            OfferTrack track = new OfferTrack(new ArrayList<>(List.of(tileA, tileB, tileC)));

            // Act
            List<OfferTileInterface> result = track.getTilesInOrder();

            // Assert
            assertEquals(List.of(tileA, tileB, tileC), result);
        }

        /**
         * Verifies that {@link OfferTrack#getFreeTiles()} returns every tile
         * when none of them is occupied by a player.
         *
         * <p>Component under test: {@code OfferTrack} — free-tile query with no busy tiles.</p>
         */
        @Test
        @DisplayName("getFreeTiles — returns all tiles when none is busy")
        void getFreeTilesReturnsAllTilesWhenNoneIsBusy() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            List<OfferTileInterface> result = track.getFreeTiles();

            // Assert
            assertEquals(List.of(tileA, tileB), result);
        }

        /**
         * Verifies that {@link OfferTrack#getFreeTiles()} excludes tiles that
         * are occupied by a player, returning only the non-busy ones.
         *
         * <p>Component under test: {@code OfferTrack} — free-tile filtering.</p>
         */
        @Test
        @DisplayName("getFreeTiles — returns only non-busy tiles")
        void getFreeTilesReturnsOnlyNonBusyTiles() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');
            tileB.setPlayer(mock(PlayerInterface.class));
            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            // Act
            List<OfferTileInterface> result = track.getFreeTiles();

            // Assert
            assertEquals(List.of(tileA, tileC), result);
        }

        /**
         * Verifies that {@link OfferTrack#getFreeTiles()} returns an empty list
         * when every tile on the track is occupied.
         *
         * <p>Component under test: {@code OfferTrack} — free-tile query with all tiles busy.</p>
         */
        @Test
        @DisplayName("getFreeTiles — returns empty list when all tiles are busy")
        void getFreeTilesReturnsEmptyListWhenAllTilesAreBusy() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            tileA.setPlayer(mock(PlayerInterface.class));
            tileB.setPlayer(mock(PlayerInterface.class));
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            List<OfferTileInterface> result = track.getFreeTiles();

            // Assert
            assertTrue(result.isEmpty());
        }

        /**
         * Verifies that {@link OfferTrack#getOrder()} returns the players
         * occupying busy tiles in track order, skipping free tiles.
         *
         * <p>Component under test: {@code OfferTrack} — player order derivation.</p>
         */
        @Test
        @DisplayName("getOrder — returns only players placed on busy tiles in track order")
        void getOrderReturnsPlayersInTrackOrder() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            tileC.setPlayer(secondPlayer);
            tileA.setPlayer(firstPlayer);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            // Act
            List<PlayerInterface> result = track.getOrder();

            // Assert
            assertEquals(List.of(firstPlayer, secondPlayer), result);
        }

        /**
         * Verifies that {@link OfferTrack#getOrder()} returns an empty list
         * when no tile on the track is occupied.
         *
         * <p>Component under test: {@code OfferTrack} — player order with no busy tiles.</p>
         */
        @Test
        @DisplayName("getOrder — returns empty list when no tile is busy")
        void getOrderReturnsEmptyListWhenNoTileIsBusy() {
            // Arrange
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            // Act
            List<PlayerInterface> result = track.getOrder();

            // Assert
            assertTrue(result.isEmpty());
        }

        /**
         * Verifies that {@link OfferTrack#getTileById(char)} returns the tile
         * whose id matches the requested character.
         *
         * <p>Component under test: {@code OfferTrack} — id-based tile lookup.</p>
         */
        @Test
        @DisplayName("getTileById — returns tile with matching id")
        void getTileByIdReturnsMatchingTile() throws PlaceTotemException {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            OfferTileInterface result = track.getTileById('B');

            // Assert
            assertSame(tileB, result);
        }

        /**
         * Verifies that {@link OfferTrack#getTileById(char)} throws a
         * {@link PlaceTotemException} with the expected message when no tile
         * on the track matches the requested id.
         *
         * <p>Component under test: {@code OfferTrack} — id-based lookup failure handling.</p>
         */
        @Test
        @DisplayName("getTileById — throws PlaceTotemException when id does not exist")
        void getTileByIdThrowsWhenIdDoesNotExist() {
            // Arrange
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            // Act
            PlaceTotemException exception = assertThrows(
                    PlaceTotemException.class,
                    () -> track.getTileById('Z')
            );

            // Assert
            assertEquals("No tile found", exception.getMessage());
        }

        /**
         * Verifies that {@link OfferTrack#getTileByPlayer(PlayerInterface)}
         * returns the tile occupied by the requested player.
         *
         * <p>Component under test: {@code OfferTrack} — player-based tile lookup.</p>
         */
        @Test
        @DisplayName("getTileByPlayer — returns tile occupied by the requested player")
        void getTileByPlayerReturnsMatchingTile() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            PlayerInterface player = mock(PlayerInterface.class);
            tileB.setPlayer(player);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            OfferTileInterface result = track.getTileByPlayer(player);

            // Assert
            assertSame(tileB, result);
        }

        /**
         * Verifies that {@link OfferTrack#getTileByPlayer(PlayerInterface)}
         * ignores free tiles and throws when the requested player is not
         * found on any occupied tile.
         *
         * <p>Component under test: {@code OfferTrack} — player-based lookup
         * with only free tiles present.</p>
         */
        @Test
        @DisplayName("getTileByPlayer — ignores free tiles")
        void getTileByPlayerIgnoresFreeTiles() {
            // Arrange
            PlayerInterface missingPlayer = mock(PlayerInterface.class);
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            // Act
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> track.getTileByPlayer(missingPlayer)
            );

            // Assert
            assertTrue(exception.getMessage().contains("No tile found"));
        }

        /**
         * Verifies that {@link OfferTrack#getTileByPlayer(PlayerInterface)}
         * throws an {@link IllegalArgumentException} when the requested player
         * is not present on the track, even if other players are.
         *
         * <p>Component under test: {@code OfferTrack} — player-based lookup failure handling.</p>
         */
        @Test
        @DisplayName("getTileByPlayer — throws when player is not on track")
        void getTileByPlayerThrowsWhenPlayerIsMissing() {
            // Arrange
            OfferTile tileA = tile('A');
            PlayerInterface placedPlayer = mock(PlayerInterface.class);
            PlayerInterface missingPlayer = mock(PlayerInterface.class);
            tileA.setPlayer(placedPlayer);
            OfferTrack track = new OfferTrack(List.of(tileA));

            // Act
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> track.getTileByPlayer(missingPlayer)
            );

            // Assert
            assertTrue(exception.getMessage().contains("No tile found"));
        }

        /**
         * Verifies that {@link OfferTrack#initPicks()} restores the remaining-pick
         * counters of every tile on the track to their original arrow-based values.
         *
         * <p>Component under test: {@code OfferTrack} — track-wide pick reinitialization.</p>
         */
        @Test
        @DisplayName("initPicks — resets all tiles")
        void initPicksResetsAllTiles() {
            // Arrange
            OfferTile tileA = new OfferTile('A', false, 2, 1, 2);
            OfferTile tileB = new OfferTile('B', true, 1, 2, 3);
            tileA.registerPick(true);
            tileA.clearRemainingPicks(false);
            tileB.clearRemainingPicks(true);
            tileB.registerPick(false);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            track.initPicks();

            // Assert
            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(1, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(2, tileB.getRemainingPicks(false));
        }

        /**
         * Verifies that {@link OfferTrack#clearRemainingPicks(boolean)} clears
         * the selected (lower) counter on every tile of the track, leaving the
         * upper counters untouched.
         *
         * <p>Component under test: {@code OfferTrack} — track-wide selective counter clearing.</p>
         */
        @Test
        @DisplayName("clearRemainingPicks — clears selected counter on every tile")
        void clearRemainingPicksClearsSelectedCounterOnEveryTile() {
            // Arrange
            OfferTile tileA = new OfferTile('A', false, 2, 3, 2);
            OfferTile tileB = new OfferTile('B', false, 1, 4, 2);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            track.clearRemainingPicks(false);

            // Assert
            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(0, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(0, tileB.getRemainingPicks(false));
        }
    }

    @Nested
    @DisplayName("Integration tests with OfferTile")
    class IntegrationTests {

        /**
         * Verifies that an {@link OfferTrack} built on real {@link OfferTile}
         * instances correctly reflects tile occupation, the resulting free-tile
         * list, and the player order after placing players via the real tiles.
         *
         * <p>Component under test: {@code OfferTrack} integrated with
         * {@code OfferTile} — occupation, free tiles and order consistency.</p>
         */
        @Test
        @DisplayName("Track reflects real tile occupation, free tiles and player order")
        void trackReflectsTileOccupationFreeTilesAndOrder() throws PlaceTotemException {
            // Arrange
            OfferTile tileA = new OfferTile('A', false, 1, 1, 2);
            OfferTile tileB = new OfferTile('B', true, 2, 0, 3);
            OfferTile tileC = new OfferTile('C', false, 0, 2, 4);
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            // Act
            track.getTileById('B').setPlayer(firstPlayer);
            track.getTileById('C').setPlayer(secondPlayer);

            // Assert
            assertEquals(List.of(firstPlayer, secondPlayer), track.getOrder());
            assertEquals(List.of(tileA), track.getFreeTiles());
            assertSame(tileB, track.getTileByPlayer(firstPlayer));
            assertSame(tileC, track.getTileByPlayer(secondPlayer));
        }

        /**
         * Verifies that {@link OfferTrack#initPicks()} restores the pick state
         * of real {@link OfferTile} instances after a mix of registrations and
         * counter clears performed directly on the tiles.
         *
         * <p>Component under test: {@code OfferTrack} integrated with
         * {@code OfferTile} — pick reinitialization after real tile operations.</p>
         */
        @Test
        @DisplayName("Track-level initPicks restores picks after real tile operations")
        void trackInitPicksRestoresPickStateAfterTileOperations() {
            // Arrange
            OfferTile tileA = new OfferTile('A', false, 2, 1, 2);
            OfferTile tileB = new OfferTile('B', true, 1, 2, 3);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));
            tileA.registerPick(true);
            tileA.registerPick(false);
            tileB.clearRemainingPicks(true);
            tileB.registerPick(false);

            assertEquals(1, tileA.getRemainingPicks(true));
            assertEquals(0, tileA.getRemainingPicks(false));
            assertEquals(0, tileB.getRemainingPicks(true));
            assertEquals(1, tileB.getRemainingPicks(false));

            // Act
            track.initPicks();

            // Assert
            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(1, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(2, tileB.getRemainingPicks(false));
        }

        /**
         * Verifies that clearing lower picks at the track level can make some
         * real tiles done while leaving others not done, depending on each
         * tile's own upper counter.
         *
         * <p>Component under test: {@code OfferTrack} integrated with
         * {@code OfferTile} — per-tile done-state consistency after a
         * track-wide counter clear.</p>
         */
        @Test
        @DisplayName("Clearing lower picks through track can make some real tiles done but not others")
        void trackClearRemainingPicksAffectsDoneStateConsistently() {
            // Arrange
            OfferTile tileA = new OfferTile('A', false, 0, 2, 2);
            OfferTile tileB = new OfferTile('B', false, 1, 2, 2);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            // Act
            track.clearRemainingPicks(false);

            // Assert
            assertTrue(tileA.isDone());
            assertFalse(tileB.isDone());

            assertEquals(0, tileA.getRemainingPicks(true));
            assertEquals(0, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(0, tileB.getRemainingPicks(false));
        }

        /**
         * Verifies that freeing a real tile via {@link OfferTile#clearOfferTile()}
         * is reflected by the track's player order and free-tile list without
         * needing any explicit update call on the track itself.
         *
         * <p>Component under test: {@code OfferTrack} integrated with
         * {@code OfferTile} — live propagation of tile state changes.</p>
         */
        @Test
        @DisplayName("Clearing a tile frees it and track order updates accordingly")
        void clearingTileUpdatesTrackOrderAndFreeTiles() {
            // Arrange
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);
            tileA.setPlayer(firstPlayer);
            tileB.setPlayer(secondPlayer);
            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertEquals(List.of(firstPlayer, secondPlayer), track.getOrder());

            // Act
            tileA.clearOfferTile();

            // Assert
            assertEquals(List.of(secondPlayer), track.getOrder());
            assertEquals(List.of(tileA), track.getFreeTiles());
        }
    }
}