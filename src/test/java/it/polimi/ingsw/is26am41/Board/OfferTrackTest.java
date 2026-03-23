package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OfferTrack")
class OfferTrackTest {

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Build an OfferTrack with tiles A-G (or fewer) all initially free. */
    private OfferTrack buildFreeTrack(char... letters) {
        List<OfferTile> tiles = new ArrayList<>();
        for (char l : letters) {
            tiles.add(new OfferTile(l, l == 'A', 1, 1, 2));
        }
        return new OfferTrack(tiles);
    }

    /** Occupy tile with the given letter via setTotem(). */
    private void occupy(OfferTrack track, char letter, Totem totem) {
        track.getTilesInOrder().stream()
                .filter(t -> t.getLetter() == letter)
                .findFirst()
                .orElseThrow()
                .setTotem(totem);
    }

    // ── fixtures ──────────────────────────────────────────────────────────────

    private OfferTrack allFree;   // A, B, C — all free
    private OfferTrack allBusy;   // A=RED, B=BLUE, C=GREEN
    private OfferTrack mixed;     // A=RED(busy), B=free, C=GREEN(busy)

    @BeforeEach
    void setUp() {
        allFree = buildFreeTrack('A', 'B', 'C');

        allBusy = buildFreeTrack('A', 'B', 'C');
        occupy(allBusy, 'A', Totem.RED);
        occupy(allBusy, 'B', Totem.BLUE);
        occupy(allBusy, 'C', Totem.YELLOW);

        mixed = buildFreeTrack('A', 'B', 'C');
        occupy(mixed, 'A', Totem.RED);
        occupy(mixed, 'C', Totem.YELLOW);
    }

    // ── getOrder() ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getOrder()")
    class GetOrder {

        @Test
        @DisplayName("returns empty list when all tiles are free")
        void emptyWhenAllFree() {
            assertTrue(allFree.getOrder().isEmpty());
        }

        @Test
        @DisplayName("returns all totems in A-G order when all tiles are busy")
        void allTotemsInOrderWhenAllBusy() {
            ArrayList<Totem> order = allBusy.getOrder();
            assertEquals(3, order.size());
            assertEquals(Totem.RED,   order.get(0));   // tile A
            assertEquals(Totem.BLUE,  order.get(1));   // tile B
            assertEquals(Totem.YELLOW, order.get(2));   // tile C
        }

        @Test
        @DisplayName("returns only busy-tile totems in A-G order for mixed state")
        void onlyBusyTilesIncluded() {
            ArrayList<Totem> order = mixed.getOrder();
            assertEquals(2, order.size());
            assertEquals(Totem.RED,   order.get(0));   // tile A
            assertEquals(Totem.YELLOW, order.get(1));   // tile C (B is skipped)
        }

        @Test
        @DisplayName("returns a new ArrayList instance each call (not aliased)")
        void returnsNewInstanceEachCall() {
            ArrayList<Totem> first  = allBusy.getOrder();
            ArrayList<Totem> second = allBusy.getOrder();
            assertNotSame(first, second);
        }

        @Test
        @DisplayName("mutating the returned list does not affect internal state")
        void mutatingReturnedListDoesNotAffectState() {
            ArrayList<Totem> order = allBusy.getOrder();
            order.clear();
            assertEquals(3, allBusy.getOrder().size());
        }

        @Test
        @DisplayName("reflects state after a tile is cleared mid-round")
        void reflectsStateAfterTileCleared() {
            allBusy.getTileByTotem(Totem.BLUE).clearOfferTile();
            ArrayList<Totem> order = allBusy.getOrder();
            assertEquals(2, order.size());
            assertTrue(order.contains(Totem.RED));
            assertTrue(order.contains(Totem.YELLOW));
            assertFalse(order.contains(Totem.BLUE));
        }

        @Test
        @DisplayName("single busy tile returns singleton list")
        void singleBusyTileReturnsSingleton() {
            OfferTrack single = buildFreeTrack('A');
            occupy(single, 'A', Totem.PURPLE);
            ArrayList<Totem> order = single.getOrder();
            assertEquals(1, order.size());
            assertEquals(Totem.PURPLE, order.get(0));
        }

        @Test
        @DisplayName("A-G order is preserved for a full 5-tile track")
        void orderPreservedForFiveTileTrack() {
            OfferTrack five = buildFreeTrack('A', 'B', 'C', 'D', 'E');
            occupy(five, 'E', Totem.RED);
            occupy(five, 'B', Totem.BLUE);
            occupy(five, 'A', Totem.YELLOW);
            // A=GREEN, B=BLUE, C=free, D=free, E=RED
            ArrayList<Totem> order = five.getOrder();
            assertEquals(3, order.size());
            assertEquals(Totem.YELLOW, order.get(0));
            assertEquals(Totem.BLUE,  order.get(1));
            assertEquals(Totem.RED,   order.get(2));
        }
    }

    // ── getTileByTotem() ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("getTileByTotem()")
    class GetTileByTotem {

        @Test
        @DisplayName("returns the correct tile for an occupied totem")
        void returnsCorrectTileForOccupiedTotem() {
            OfferTile tile = allBusy.getTileByTotem(Totem.BLUE);
            assertNotNull(tile);
            assertEquals('B', tile.getLetter());
            assertEquals(Totem.BLUE, tile.getTotem());
        }

        @Test
        @DisplayName("throws IllegalStateException when totem is not present")
        void throwsWhenTotemNotPresent() {
            assertThrows(IllegalStateException.class,
                    () -> allFree.getTileByTotem(Totem.RED));
        }

        @Test
        @DisplayName("throws after the tile has been cleared")
        void throwsAfterTileCleared() {
            allBusy.getTileByTotem(Totem.RED).clearOfferTile();
            assertThrows(IllegalStateException.class,
                    () -> allBusy.getTileByTotem(Totem.RED));
        }

        @Test
        @DisplayName("returned tile can be used to clear it (PickCard end-of-action)")
        void returnedTileCanBeCleared() {
            OfferTile tile = allBusy.getTileByTotem(Totem.YELLOW);
            tile.clearOfferTile();
            assertFalse(tile.isBusy());
            assertNull(tile.getTotem());
        }

        @Test
        @DisplayName("works for every totem in a fully occupied track")
        void worksForEveryTotemInFullyOccupiedTrack() {
            Totem[] totems = {Totem.RED, Totem.BLUE, Totem.YELLOW};
            char[]  letters = {'A', 'B', 'C'};
            for (int i = 0; i < totems.length; i++) {
                OfferTile tile = allBusy.getTileByTotem(totems[i]);
                assertEquals(totems[i], tile.getTotem());
                assertEquals(letters[i], tile.getLetter());
            }
        }

        @Test
        @DisplayName("finds totem in mixed track (busy among free tiles)")
        void findsTotemInMixedTrack() {
            OfferTile tile = mixed.getTileByTotem(Totem.YELLOW);
            assertEquals('C', tile.getLetter());
        }
    }

    // ── getFreeTiles() ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getFreeTiles()")
    class GetFreeTiles {

        @Test
        @DisplayName("returns all tiles when all are free")
        void returnsAllTilesWhenAllFree() {
            assertEquals(3, allFree.getFreeTiles().size());
        }

        @Test
        @DisplayName("returns empty list when all tiles are busy")
        void emptyWhenAllBusy() {
            assertTrue(allBusy.getFreeTiles().isEmpty());
        }

        @Test
        @DisplayName("returns only free tiles in mixed state")
        void onlyFreeTilesInMixedState() {
            List<OfferTile> free = mixed.getFreeTiles();
            assertEquals(1, free.size());
            assertEquals('B', free.get(0).getLetter());
        }

        @Test
        @DisplayName("free tiles are all not busy")
        void freeTilesAreAllNotBusy() {
            List<OfferTile> free = mixed.getFreeTiles();
            free.forEach(t -> assertFalse(t.isBusy()));
        }

        @Test
        @DisplayName("reflects state after clearing a tile")
        void reflectsStateAfterClear() {
            allBusy.getTileByTotem(Totem.RED).clearOfferTile();
            List<OfferTile> free = allBusy.getFreeTiles();
            assertEquals(1, free.size());
            assertEquals('A', free.get(0).getLetter());
        }

        @Test
        @DisplayName("maintains A-G ordering among free tiles")
        void maintainsOrderAmongFreeTiles() {
            // A=RED(busy), B=free, C=free
            List<OfferTile> free = mixed.getFreeTiles();
            // only B is free
            assertEquals('B', free.get(0).getLetter());
        }
    }

    // ── getTilesInOrder() ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("getTilesInOrder()")
    class GetTilesInOrder {

        @Test
        @DisplayName("returns all tiles including both busy and free")
        void returnsAllTiles() {
            assertEquals(3, allBusy.getTilesInOrder().size());
        }

        @Test
        @DisplayName("tiles are in A-G insertion order")
        void tilesInInsertionOrder() {
            List<OfferTile> tiles = allFree.getTilesInOrder();
            assertEquals('A', tiles.get(0).getLetter());
            assertEquals('B', tiles.get(1).getLetter());
            assertEquals('C', tiles.get(2).getLetter());
        }

        @Test
        @DisplayName("returned list is live: mutations via tile objects are visible")
        void liveMutationsVisibleThroughGetTilesInOrder() {
            allFree.getTilesInOrder().get(0).setTotem(Totem.RED);
            assertTrue(allFree.getTilesInOrder().get(0).isBusy());
        }
    }

    // ── Full PickCard simulation ───────────────────────────────────────────────

    @Nested
    @DisplayName("PickCard simulation (integration)")
    class PickCardSimulation {

        @Test
        @DisplayName("full 3-player round: getOrder() → act → clearOfferTile")
        void fullThreePlayerRound() {
            // After PlaceTotem: A=RED, B=BLUE, C=GREEN
            OfferTrack track = buildFreeTrack('A', 'B', 'C');
            occupy(track, 'A', Totem.RED);
            occupy(track, 'B', Totem.BLUE);
            occupy(track, 'C', Totem.YELLOW);

            ArrayList<Totem> order = track.getOrder();
            assertEquals(List.of(Totem.RED, Totem.BLUE, Totem.YELLOW), order);

            // Simulate: each player acts then tile is cleared
            for (Totem t : order) {
                OfferTile tile = track.getTileByTotem(t);
                // ... player action happens here in real game ...
                tile.clearOfferTile();
            }

            // End of PickCard: all tiles free
            assertEquals(3, track.getFreeTiles().size());
            assertTrue(track.getOrder().isEmpty());
        }

        @Test
        @DisplayName("getOrder snapshot is stable: clearing tiles mid-iteration does not affect pre-built list")
        void snapshotStableDuringIteration() {
            OfferTrack track = buildFreeTrack('A', 'B', 'C');
            occupy(track, 'A', Totem.RED);
            occupy(track, 'B', Totem.BLUE);
            occupy(track, 'C', Totem.YELLOW);

            // Snapshot built BEFORE loop
            ArrayList<Totem> order = track.getOrder();

            // Even if a tile is cleared inside the loop, the snapshot is unaffected
            track.getTileByTotem(Totem.RED).clearOfferTile();

            // The snapshot still contains RED
            assertEquals(3, order.size());
            assertTrue(order.contains(Totem.RED));
        }
    }
}