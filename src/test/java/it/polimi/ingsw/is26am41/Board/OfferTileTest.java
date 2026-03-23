package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OfferTile")
class OfferTileTest {

    // ── fixtures ──────────────────────────────────────────────────────────────

    /** Tile A (5-player ham tile): ham=true, 0 up-arrows, 0 down-arrows. */
    private OfferTile tileA;
    /** Tile B (standard): ham=false, 0 up-arrows, 1 down-arrow, minPlayers=2. */
    private OfferTile tileB;
    /** Tile C (dual-arrow): ham=false, 1 up-arrow, 1 down-arrow, minPlayers=3. */
    private OfferTile tileC;

    @BeforeEach
    void setUp() {
        tileA = new OfferTile('A', true,  0, 0, 5);
        tileB = new OfferTile('B', false, 0, 1, 2);
        tileC = new OfferTile('C', false, 1, 1, 3);
    }

    // ── Construction / immutable attributes ───────────────────────────────────

    @Nested
    @DisplayName("Immutable attributes after construction")
    class ImmutableAttributes {

        @Test
        @DisplayName("getLetter() returns the correct letter")
        void getLetterReturnsCorrectLetter() {
            assertEquals('A', tileA.getLetter());
            assertEquals('B', tileB.getLetter());
            assertEquals('C', tileC.getLetter());
        }

        @Test
        @DisplayName("isHam() is true only for ham tile")
        void isHamCorrect() {
            assertTrue(tileA.isHam());
            assertFalse(tileB.isHam());
            assertFalse(tileC.isHam());
        }

        @Test
        @DisplayName("getNumUpArrows() returns correct value")
        void getNumUpArrowsCorrect() {
            assertEquals(0, tileA.getNumUpArrows());
            assertEquals(0, tileB.getNumUpArrows());
            assertEquals(1, tileC.getNumUpArrows());
        }

        @Test
        @DisplayName("getNumDownArrows() returns correct value")
        void getNumDownArrowsCorrect() {
            assertEquals(0, tileA.getNumDownArrows());
            assertEquals(1, tileB.getNumDownArrows());
            assertEquals(1, tileC.getNumDownArrows());
        }

        @Test
        @DisplayName("getMinPlayers() returns correct value")
        void getMinPlayersCorrect() {
            assertEquals(5, tileA.getMinPlayers());
            assertEquals(2, tileB.getMinPlayers());
            assertEquals(3, tileC.getMinPlayers());
        }

        @Test
        @DisplayName("new tile is not busy")
        void newTileIsNotBusy() {
            assertFalse(tileA.isBusy());
            assertFalse(tileB.isBusy());
        }

        @Test
        @DisplayName("new tile has null totem")
        void newTileHasNullTotem() {
            assertNull(tileA.getTotem());
            assertNull(tileB.getTotem());
        }
    }

    // ── setTotem() ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("setTotem()")
    class SetTotem {

        @Test
        @DisplayName("tile becomes busy after setTotem")
        void tileBecomeBusyAfterSetTotem() {
            tileB.setTotem(Totem.RED);
            assertTrue(tileB.isBusy());
        }

        @Test
        @DisplayName("getTotem returns the assigned totem")
        void getTotemReturnsAssignedTotem() {
            tileB.setTotem(Totem.BLUE);
            assertEquals(Totem.BLUE, tileB.getTotem());
        }

        @Test
        @DisplayName("immutable attributes unchanged after setTotem")
        void immutableAttributesUnchangedAfterSetTotem() {
            tileB.setTotem(Totem.RED);
            assertEquals('B',  tileB.getLetter());
            assertFalse(tileB.isHam());
            assertEquals(0,    tileB.getNumUpArrows());
            assertEquals(1,    tileB.getNumDownArrows());
            assertEquals(2,    tileB.getMinPlayers());
        }

        @Test
        @DisplayName("all totem values can be set on any tile")
        void allTotemValuesCanBeSet() {
            for (Totem t : Totem.values()) {
                OfferTile tile = new OfferTile('D', false, 1, 0, 2);
                tile.setTotem(t);
                assertEquals(t, tile.getTotem());
                assertTrue(tile.isBusy());
            }
        }

        @Test
        @DisplayName("overwriting totem replaces previous value (no guard in tile)")
        void overwritingTotemReplacesPreviousValue() {
            tileB.setTotem(Totem.RED);
            tileB.setTotem(Totem.PURPLE);
            assertEquals(Totem.PURPLE, tileB.getTotem());
            assertTrue(tileB.isBusy());
        }
    }

    // ── clearOfferTile() ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("clearOfferTile()")
    class ClearOfferTile {

        @Test
        @DisplayName("tile becomes free after clear")
        void tileBecomesNotBusyAfterClear() {
            tileB.setTotem(Totem.RED);
            tileB.clearOfferTile();
            assertFalse(tileB.isBusy());
        }

        @Test
        @DisplayName("totem is null after clear")
        void totemIsNullAfterClear() {
            tileB.setTotem(Totem.RED);
            tileB.clearOfferTile();
            assertNull(tileB.getTotem());
        }

        @Test
        @DisplayName("immutable attributes NOT reset by clearOfferTile")
        void immutableAttributesNotResetByClear() {
            tileC.setTotem(Totem.BLUE);
            tileC.clearOfferTile();
            assertEquals('C',  tileC.getLetter());
            assertFalse(tileC.isHam());
            assertEquals(1,    tileC.getNumUpArrows());
            assertEquals(1,    tileC.getNumDownArrows());
            assertEquals(3,    tileC.getMinPlayers());
        }

        @Test
        @DisplayName("clear on already-free tile is idempotent (no exception)")
        void clearOnFreeTileIsIdempotent() {
            assertDoesNotThrow(() -> tileB.clearOfferTile());
            assertFalse(tileB.isBusy());
            assertNull(tileB.getTotem());
        }

        @Test
        @DisplayName("repeated clears remain idempotent")
        void repeatedClearsAreIdempotent() {
            tileB.setTotem(Totem.PURPLE);
            tileB.clearOfferTile();
            assertDoesNotThrow(() -> tileB.clearOfferTile());
            assertFalse(tileB.isBusy());
            assertNull(tileB.getTotem());
        }

        @Test
        @DisplayName("tile can be reoccupied after clear (round cycle)")
        void tileCanBeReoccupiedAfterClear() {
            tileB.setTotem(Totem.RED);
            tileB.clearOfferTile();
            tileB.setTotem(Totem.BLUE);
            assertTrue(tileB.isBusy());
            assertEquals(Totem.BLUE, tileB.getTotem());
        }
    }
}