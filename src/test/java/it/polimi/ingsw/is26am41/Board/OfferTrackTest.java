package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Model.Player.Player;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTile;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OfferTrack")
class OfferTrackTest {

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Player makePlayer(String name) {
        return new Player(name, Totem.RED);
    }

    private OfferTile makeTile(char letter, int up, int down) {
        return new OfferTile(letter, false, up, down, 2);
    }

    // -------------------------------------------------------------------------
    // Fixture shared across most nested classes
    // -------------------------------------------------------------------------

    /** Three-tile track: B(0↑1↓), C(1↑0↓), D(0↑2↓). */
    private OfferTrack track;
    private List<OfferTileInterface> tiles;
    private Player p1, p2, p3;

    @BeforeEach
    void setUp() {
        p1 = makePlayer("Alice");
        p2 = makePlayer("Bob");
        p3 = makePlayer("Carol");

        tiles = new ArrayList<>(Arrays.asList(
                makeTile('B', 0, 1),
                makeTile('C', 1, 0),
                makeTile('D', 0, 2)
        ));
        track = new OfferTrack(tiles);
    }

    // =========================================================================
    // Constructor
    // =========================================================================

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("Track created with an empty list has no tiles")
        void emptyTrack_noTiles() {
            OfferTrack empty = new OfferTrack(new ArrayList<>());
            assertTrue(empty.getTilesInOrder().isEmpty());
        }

        @Test
        @DisplayName("getTilesInOrder returns the same list passed at construction")
        void getTilesInOrder_sameReference() {
            assertSame(tiles, track.getTilesInOrder());
        }
    }

    // =========================================================================
    // getOrder
    // =========================================================================

    @Nested
    @DisplayName("getOrder")
    class GetOrderTests {

        @Test
        @DisplayName("Returns empty list when no tile is occupied (isBusy=false for all)")
        void getOrder_empty_noTilesBusy() {
            assertTrue(track.getOrder().isEmpty());
        }

        @Test
        @DisplayName("Returns only the players on busy tiles, in left-to-right order")
        void getOrder_twoPlayers_correctOrder() {
            tiles.get(0).setPlayer(p1); // B → first
            tiles.get(2).setPlayer(p3); // D → third

            ArrayList<PlayerInterface> order = track.getOrder();
            assertEquals(2, order.size());
            assertSame(p1, order.get(0));
            assertSame(p3, order.get(1));
        }

        @Test
        @DisplayName("Returns all players when all tiles are occupied")
        void getOrder_allBusy_fullList() {
            tiles.get(0).setPlayer(p1);
            tiles.get(1).setPlayer(p2);
            tiles.get(2).setPlayer(p3);

            ArrayList<PlayerInterface> order = track.getOrder();
            assertEquals(3, order.size());
            assertSame(p1, order.get(0));
            assertSame(p2, order.get(1));
            assertSame(p3, order.get(2));
        }

        @Test
        @DisplayName("Returns single player list when only one tile is occupied")
        void getOrder_oneTileBusy() {
            tiles.get(1).setPlayer(p2);
            ArrayList<PlayerInterface> order = track.getOrder();
            assertEquals(1, order.size());
            assertSame(p2, order.get(0));
        }

        @Test
        @DisplayName("After clearing a tile, its player no longer appears in getOrder")
        void getOrder_afterClear_playerGone() {
            tiles.get(0).setPlayer(p1);
            tiles.get(0).clearOfferTile();
            assertTrue(track.getOrder().isEmpty());
        }
    }

    // =========================================================================
    // getTileByPlayer
    // =========================================================================

    @Nested
    @DisplayName("getTileByPlayer")
    class GetTileByPlayerTests {

        @Test
        @DisplayName("Returns the correct tile for the first tile in the list")
        void found_firstTile() {
            tiles.get(0).setPlayer(p1);
            assertSame(tiles.get(0), track.getTileByPlayer(p1));
        }

        @Test
        @DisplayName("Returns the correct tile for a middle tile")
        void found_middleTile() {
            tiles.get(1).setPlayer(p2);
            assertSame(tiles.get(1), track.getTileByPlayer(p2));
        }

        @Test
        @DisplayName("Returns the correct tile for the last tile")
        void found_lastTile() {
            tiles.get(2).setPlayer(p3);
            assertSame(tiles.get(2), track.getTileByPlayer(p3));
        }

        @Test
        @DisplayName("Throws IllegalStateException when player not on any tile (throw path)")
        void notFound_throws() {
            assertThrows(IllegalStateException.class,
                    () -> track.getTileByPlayer(p1));
        }

        @Test
        @DisplayName("Throws after the player's tile has been cleared")
        void clearedTile_throws() {
            tiles.get(0).setPlayer(p1);
            tiles.get(0).clearOfferTile();
            assertThrows(IllegalStateException.class,
                    () -> track.getTileByPlayer(p1));
        }

        @Test
        @DisplayName("Throws on empty track")
        void emptyTrack_throws() {
            OfferTrack empty = new OfferTrack(new ArrayList<>());
            assertThrows(IllegalStateException.class,
                    () -> empty.getTileByPlayer(p1));
        }

        @Test
        @DisplayName("Does not return a busy tile occupied by a different player")
        void busyTile_wrongPlayer_skipped() {
            tiles.get(0).setPlayer(p1); // tile 0 is busy with p1, not p2
            assertThrows(IllegalStateException.class,
                    () -> track.getTileByPlayer(p2));
        }
    }

    // =========================================================================
    // getFreeTiles
    // =========================================================================

    @Nested
    @DisplayName("getFreeTiles")
    class GetFreeTilesTests {

        @Test
        @DisplayName("All tiles free when no one has placed (all !isBusy → included)")
        void allFree_noneOccupied() {
            assertEquals(3, track.getFreeTiles().size());
        }

        @Test
        @DisplayName("Busy tiles are excluded from the free list")
        void oneBusy_twoFree() {
            tiles.get(1).setPlayer(p2);
            List<OfferTileInterface> free = track.getFreeTiles();
            assertEquals(2, free.size());
            assertFalse(free.contains(tiles.get(1)));
        }

        @Test
        @DisplayName("Returns empty list when all tiles are occupied")
        void allBusy_emptyFreeList() {
            tiles.get(0).setPlayer(p1);
            tiles.get(1).setPlayer(p2);
            tiles.get(2).setPlayer(p3);
            assertTrue(track.getFreeTiles().isEmpty());
        }

        @Test
        @DisplayName("Freed tile reappears in free list after clear")
        void cleared_reappearsInFreeList() {
            tiles.get(0).setPlayer(p1);
            tiles.get(0).clearOfferTile();
            assertEquals(3, track.getFreeTiles().size());
        }

        @Test
        @DisplayName("Free list preserves A-G order (only free tiles, same order)")
        void freeTiles_preserveOrder() {
            tiles.get(1).setPlayer(p2); // C is busy; B and D are free
            List<OfferTileInterface> free = track.getFreeTiles();
            assertSame(tiles.get(0), free.get(0)); // B
            assertSame(tiles.get(2), free.get(1)); // D
        }
    }

    // =========================================================================
    // getTilesInOrder
    // =========================================================================

    @Nested
    @DisplayName("getTilesInOrder")
    class GetTilesInOrderTests {

        @Test
        @DisplayName("Returns the complete tile list in A-G order")
        void returnsAll() {
            List<OfferTileInterface> all = track.getTilesInOrder();
            assertEquals(3, all.size());
            assertSame(tiles.get(0), all.get(0));
            assertSame(tiles.get(1), all.get(1));
            assertSame(tiles.get(2), all.get(2));
        }

        @Test
        @DisplayName("Result is not affected by occupancy state of tiles")
        void returnsAll_evenWhenBusy() {
            tiles.get(0).setPlayer(p1);
            assertEquals(3, track.getTilesInOrder().size());
        }
    }

    // =========================================================================
    // initPicks
    // =========================================================================

    @Nested
    @DisplayName("initPicks")
    class InitPicksTests {

        @Test
        @DisplayName("initPicks restores remaining picks on all tiles")
        void initPicks_allTilesRestored() {
            // Exhaust all picks
            tiles.get(0).registerPick(false); // B: down 1→0
            tiles.get(1).registerPick(true);  // C: up  1→0
            tiles.get(2).registerPick(false); // D: down 2→1
            tiles.get(2).registerPick(false); // D: down 1→0

            // All tiles should be done now
            assertTrue(tiles.get(0).isDone());
            assertTrue(tiles.get(1).isDone());
            assertTrue(tiles.get(2).isDone());

            track.initPicks();

            // After init: none should be done
            assertFalse(tiles.get(0).isDone(), "Tile B should have picks restored");
            assertFalse(tiles.get(1).isDone(), "Tile C should have picks restored");
            assertFalse(tiles.get(2).isDone(), "Tile D should have picks restored");
        }

        @Test
        @DisplayName("initPicks on an empty track does not throw")
        void initPicks_emptyTrack_noThrow() {
            OfferTrack empty = new OfferTrack(new ArrayList<>());
            assertDoesNotThrow(empty::initPicks);
        }

        @Test
        @DisplayName("initPicks is idempotent: calling twice has the same outcome")
        void initPicks_idempotent() {
            tiles.get(1).registerPick(true);
            track.initPicks();
            track.initPicks();
            assertFalse(tiles.get(1).isDone());
        }
    }

    // =========================================================================
    // clearRemainingPicks
    // =========================================================================

    @Nested
    @DisplayName("clearRemainingPicks")
    class ClearRemainingPicksTests {

        // --- upperRow = true ---

        @Test
        @DisplayName("clearRemainingPicks(true) clears up-arrows on all tiles")
        void clearUpper_allUpPicksZeroed() {
            // Tiles B(0↑), C(1↑), D(0↑) – only C has up arrows
            track.clearRemainingPicks(true);

            // B: up was 0, down still 1 → NOT done (down untouched)
            assertFalse(tiles.get(0).isDone());
            // C: up was 1, now 0; down was 0 → done
            assertTrue(tiles.get(1).isDone());
            // D: up was 0, down still 2 → NOT done
            assertFalse(tiles.get(2).isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(true) does NOT zero down-arrows")
        void clearUpper_doesNotTouchDown() {
            track.clearRemainingPicks(true);
            // Tile D still has 2 down-arrows → not done
            assertFalse(tiles.get(2).isDone());
        }

        // --- upperRow = false ---

        @Test
        @DisplayName("clearRemainingPicks(false) clears down-arrows on all tiles")
        void clearLower_allDownPicksZeroed() {
            // B(0↑1↓), C(1↑0↓), D(0↑2↓)
            track.clearRemainingPicks(false);

            // B: down now 0, up was 0 → done
            assertTrue(tiles.get(0).isDone());
            // C: down was 0, up still 1 → NOT done
            assertFalse(tiles.get(1).isDone());
            // D: down now 0, up was 0 → done
            assertTrue(tiles.get(2).isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(false) does NOT zero up-arrows")
        void clearLower_doesNotTouchUp() {
            track.clearRemainingPicks(false);
            // Tile C still has 1 up-arrow → not done
            assertFalse(tiles.get(1).isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks on an empty track does not throw")
        void clearPicks_emptyTrack_noThrow() {
            OfferTrack empty = new OfferTrack(new ArrayList<>());
            assertDoesNotThrow(() -> empty.clearRemainingPicks(true));
            assertDoesNotThrow(() -> empty.clearRemainingPicks(false));
        }

        @Test
        @DisplayName("Calling both clearRemainingPicks(true) then (false) leaves all tiles done")
        void clearBothRows_allTilesDone() {
            track.clearRemainingPicks(true);
            track.clearRemainingPicks(false);
            for (OfferTileInterface t : tiles) {
                assertTrue(t.isDone(), "Tile " + t.getLetter() + " should be done");
            }
        }
    }
}