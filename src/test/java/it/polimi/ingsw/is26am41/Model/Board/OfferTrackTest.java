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

class OfferTrackTest {

    private OfferTile tile(char id) {
        return new OfferTile(id, false, 1, 1, 2);
    }

    @Nested
    @DisplayName("Unit tests")
    class UnitTests {

        @Test
        @DisplayName("getTilesInOrder returns tiles in original order")
        void getTilesInOrderReturnsOriginalOrder() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');

            OfferTrack track = new OfferTrack(new ArrayList<>(List.of(tileA, tileB, tileC)));

            assertEquals(List.of(tileA, tileB, tileC), track.getTilesInOrder());
        }

        @Test
        @DisplayName("getFreeTiles returns all tiles when none is busy")
        void getFreeTilesReturnsAllTilesWhenNoneIsBusy() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertEquals(List.of(tileA, tileB), track.getFreeTiles());
        }

        @Test
        @DisplayName("getFreeTiles returns only non-busy tiles")
        void getFreeTilesReturnsOnlyNonBusyTiles() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');

            tileB.setPlayer(mock(PlayerInterface.class));

            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            assertEquals(List.of(tileA, tileC), track.getFreeTiles());
        }

        @Test
        @DisplayName("getFreeTiles returns empty list when all tiles are busy")
        void getFreeTilesReturnsEmptyListWhenAllTilesAreBusy() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');

            tileA.setPlayer(mock(PlayerInterface.class));
            tileB.setPlayer(mock(PlayerInterface.class));

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertTrue(track.getFreeTiles().isEmpty());
        }

        @Test
        @DisplayName("getOrder returns only players placed on busy tiles in track order")
        void getOrderReturnsPlayersInTrackOrder() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            OfferTile tileC = tile('C');

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            tileC.setPlayer(secondPlayer);
            tileA.setPlayer(firstPlayer);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            assertEquals(List.of(firstPlayer, secondPlayer), track.getOrder());
        }

        @Test
        @DisplayName("getOrder returns empty list when no tile is busy")
        void getOrderReturnsEmptyListWhenNoTileIsBusy() {
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            assertTrue(track.getOrder().isEmpty());
        }

        @Test
        @DisplayName("getTileById returns tile with matching id")
        void getTileByIdReturnsMatchingTile() throws PlaceTotemException {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertSame(tileB, track.getTileById('B'));
        }

        @Test
        @DisplayName("getTileById throws PlaceTotemException when id does not exist")
        void getTileByIdThrowsWhenIdDoesNotExist() {
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            PlaceTotemException exception = assertThrows(
                    PlaceTotemException.class,
                    () -> track.getTileById('Z')
            );

            assertEquals("No tile found", exception.getMessage());
        }

        @Test
        @DisplayName("getTileByPlayer returns tile occupied by the requested player")
        void getTileByPlayerReturnsMatchingTile() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');
            PlayerInterface player = mock(PlayerInterface.class);

            tileB.setPlayer(player);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertSame(tileB, track.getTileByPlayer(player));
        }

        @Test
        @DisplayName("getTileByPlayer ignores free tiles")
        void getTileByPlayerIgnoresFreeTiles() {
            PlayerInterface missingPlayer = mock(PlayerInterface.class);
            OfferTrack track = new OfferTrack(List.of(tile('A'), tile('B')));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> track.getTileByPlayer(missingPlayer)
            );

            assertTrue(exception.getMessage().contains("No tile found"));
        }

        @Test
        @DisplayName("getTileByPlayer throws when player is not on track")
        void getTileByPlayerThrowsWhenPlayerIsMissing() {
            OfferTile tileA = tile('A');
            PlayerInterface placedPlayer = mock(PlayerInterface.class);
            PlayerInterface missingPlayer = mock(PlayerInterface.class);

            tileA.setPlayer(placedPlayer);

            OfferTrack track = new OfferTrack(List.of(tileA));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> track.getTileByPlayer(missingPlayer)
            );

            assertTrue(exception.getMessage().contains("No tile found"));
        }

        @Test
        @DisplayName("initPicks resets all tiles")
        void initPicksResetsAllTiles() {
            OfferTile tileA = new OfferTile('A', false, 2, 1, 2);
            OfferTile tileB = new OfferTile('B', true, 1, 2, 3);

            tileA.registerPick(true);
            tileA.clearRemainingPicks(false);
            tileB.clearRemainingPicks(true);
            tileB.registerPick(false);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            track.initPicks();

            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(1, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(2, tileB.getRemainingPicks(false));
        }

        @Test
        @DisplayName("clearRemainingPicks clears selected counter on every tile")
        void clearRemainingPicksClearsSelectedCounterOnEveryTile() {
            OfferTile tileA = new OfferTile('A', false, 2, 3, 2);
            OfferTile tileB = new OfferTile('B', false, 1, 4, 2);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            track.clearRemainingPicks(false);

            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(0, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(0, tileB.getRemainingPicks(false));
        }
    }

    @Nested
    @DisplayName("Integration tests with OfferTile")
    class IntegrationTests {

        @Test
        @DisplayName("Track reflects real tile occupation, free tiles and player order")
        void trackReflectsTileOccupationFreeTilesAndOrder() throws PlaceTotemException {
            OfferTile tileA = new OfferTile('A', false, 1, 1, 2);
            OfferTile tileB = new OfferTile('B', true, 2, 0, 3);
            OfferTile tileC = new OfferTile('C', false, 0, 2, 4);

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB, tileC));

            track.getTileById('B').setPlayer(firstPlayer);
            track.getTileById('C').setPlayer(secondPlayer);

            assertEquals(List.of(firstPlayer, secondPlayer), track.getOrder());
            assertEquals(List.of(tileA), track.getFreeTiles());
            assertSame(tileB, track.getTileByPlayer(firstPlayer));
            assertSame(tileC, track.getTileByPlayer(secondPlayer));
        }

        @Test
        @DisplayName("Track-level initPicks restores picks after real tile operations")
        void trackInitPicksRestoresPickStateAfterTileOperations() {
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

            track.initPicks();

            assertEquals(2, tileA.getRemainingPicks(true));
            assertEquals(1, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(2, tileB.getRemainingPicks(false));
        }

        @Test
        @DisplayName("Clearing lower picks through track can make some real tiles done but not others")
        void trackClearRemainingPicksAffectsDoneStateConsistently() {
            OfferTile tileA = new OfferTile('A', false, 0, 2, 2);
            OfferTile tileB = new OfferTile('B', false, 1, 2, 2);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            track.clearRemainingPicks(false);

            assertTrue(tileA.isDone());
            assertFalse(tileB.isDone());

            assertEquals(0, tileA.getRemainingPicks(true));
            assertEquals(0, tileA.getRemainingPicks(false));
            assertEquals(1, tileB.getRemainingPicks(true));
            assertEquals(0, tileB.getRemainingPicks(false));
        }

        @Test
        @DisplayName("Clearing a tile frees it and track order updates accordingly")
        void clearingTileUpdatesTrackOrderAndFreeTiles() {
            OfferTile tileA = tile('A');
            OfferTile tileB = tile('B');

            PlayerInterface firstPlayer = mock(PlayerInterface.class);
            PlayerInterface secondPlayer = mock(PlayerInterface.class);

            tileA.setPlayer(firstPlayer);
            tileB.setPlayer(secondPlayer);

            OfferTrack track = new OfferTrack(List.of(tileA, tileB));

            assertEquals(List.of(firstPlayer, secondPlayer), track.getOrder());

            tileA.clearOfferTile();

            assertEquals(List.of(secondPlayer), track.getOrder());
            assertEquals(List.of(tileA), track.getFreeTiles());
        }
    }
}