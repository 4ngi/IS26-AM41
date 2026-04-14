package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Model.Player.Player;
import it.polimi.ingsw.is26am41.Model.Board.OfferTile;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OfferTile")
class OfferTileTest {

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Creates a player stub; only used to verify setPlayer/getPlayer behaviour. */
    private Player makePlayer(String name) {
        return new Player(name, Totem.RED);
    }

    /**
     * Factory for OfferTile with minPlayers=2 (most common case).
     * Tests that care about minPlayers create tiles directly.
     */
    private OfferTile tile(char letter, boolean ham, int up, int down) {
        return new OfferTile(letter, ham, up, down, 2);
    }

    // =========================================================================
    // Constructor & simple getters
    // =========================================================================

    @Nested
    @DisplayName("Constructor and getters")
    class ConstructorTests {

        @Test
        @DisplayName("getLetter returns the letter passed at construction")
        void getLetter_correct() {
            assertEquals('C', tile('C', false, 1, 0).getLetter());
        }

        @Test
        @DisplayName("isHam returns true when ham=true")
        void isHam_true() {
            assertTrue(tile('A', true, 0, 0).isHam());
        }

        @Test
        @DisplayName("isHam returns false when ham=false")
        void isHam_false() {
            assertFalse(tile('B', false, 0, 1).isHam());
        }

        @Test
        @DisplayName("getNumUpArrows returns the value passed at construction")
        void getNumUpArrows_correct() {
            assertEquals(2, tile('F', false, 2, 0).getNumUpArrows());
        }

        @Test
        @DisplayName("getNumDownArrows returns the value passed at construction")
        void getNumDownArrows_correct() {
            assertEquals(2, tile('D', false, 0, 2).getNumDownArrows());
        }

        @Test
        @DisplayName("getMinPlayers returns the value passed at construction")
        void getMinPlayers_correct() {
            OfferTile t = new OfferTile('E', false, 1, 1, 3);
            assertEquals(3, t.getMinPlayers());
        }

        @Test
        @DisplayName("isBusy is false immediately after construction")
        void isBusy_initiallyFalse() {
            assertFalse(tile('B', false, 0, 1).isBusy());
        }

        @Test
        @DisplayName("getPlayer returns null immediately after construction")
        void getPlayer_initiallyNull() {
            assertNull(tile('C', false, 1, 0).getPlayer());
        }

        @Test
        @DisplayName("Tile A: ham=true, minPlayers=5 (5-player-only tile from JSON)")
        void tileA_hamAndMinPlayers() {
            OfferTile a = new OfferTile('A', true, 0, 0, 5);
            assertTrue(a.isHam());
            assertEquals(5, a.getMinPlayers());
            assertEquals(0, a.getNumUpArrows());
            assertEquals(0, a.getNumDownArrows());
        }
    }

    // =========================================================================
    // setPlayer / isBusy / getPlayer
    // =========================================================================

    @Nested
    @DisplayName("setPlayer / isBusy / getPlayer")
    class SetPlayerTests {

        @Test
        @DisplayName("setPlayer marks tile as busy")
        void setPlayer_marksBusy() {
            OfferTile t = tile('B', false, 0, 1);
            t.setPlayer(makePlayer("Alice"));
            assertTrue(t.isBusy());
        }

        @Test
        @DisplayName("setPlayer stores the player reference")
        void setPlayer_storesReference() {
            OfferTile t = tile('B', false, 0, 1);
            Player p = makePlayer("Alice");
            t.setPlayer(p);
            assertSame(p, t.getPlayer());
        }

        @Test
        @DisplayName("setPlayer with null player is accepted (busy=true, player=null)")
        void setPlayer_null_busyTrue() {
            // Game logic may set null; class should not crash.
            OfferTile t = tile('C', false, 1, 0);
            t.setPlayer(null);
            assertTrue(t.isBusy());
            assertNull(t.getPlayer());
        }
    }

    // =========================================================================
    // clearOfferTile
    // =========================================================================

    @Nested
    @DisplayName("clearOfferTile")
    class ClearOfferTileTests {

        @Test
        @DisplayName("clearOfferTile sets isBusy to false")
        void clear_notBusy() {
            OfferTile t = tile('B', false, 0, 1);
            t.setPlayer(makePlayer("Bob"));
            t.clearOfferTile();
            assertFalse(t.isBusy());
        }

        @Test
        @DisplayName("clearOfferTile sets player to null")
        void clear_playerNull() {
            OfferTile t = tile('C', false, 1, 0);
            t.setPlayer(makePlayer("Carol"));
            t.clearOfferTile();
            assertNull(t.getPlayer());
        }

        @Test
        @DisplayName("clearOfferTile on an already-clear tile is idempotent")
        void clear_idempotent() {
            OfferTile t = tile('D', false, 0, 2);
            t.clearOfferTile(); // was never set
            assertFalse(t.isBusy());
            assertNull(t.getPlayer());
        }
    }

    // =========================================================================
    // initPicks
    // =========================================================================

    @Nested
    @DisplayName("initPicks")
    class InitPicksTests {

        @Test
        @DisplayName("initPicks restores upRemainingPicks to numUpArrows")
        void initPicks_restoresUp() {
            OfferTile t = tile('C', false, 1, 0);
            t.registerPick(true);    // up → 0, tile is done
            assertTrue(t.isDone());

            t.initPicks();
            assertFalse(t.isDone()); // up restored to 1
        }

        @Test
        @DisplayName("initPicks restores downRemainingPicks to numDownArrows")
        void initPicks_restoresDown() {
            OfferTile t = tile('B', false, 0, 1);
            t.registerPick(false);   // down → 0, tile is done
            assertTrue(t.isDone());

            t.initPicks();
            assertFalse(t.isDone()); // down restored to 1
        }

        @Test
        @DisplayName("initPicks restores both up and down counts simultaneously")
        void initPicks_restoresBoth() {
            OfferTile t = tile('E', false, 1, 1);
            t.registerPick(true);
            t.registerPick(false);
            assertTrue(t.isDone());

            t.initPicks();
            assertFalse(t.isDone()); // both restored
        }

        @Test
        @DisplayName("initPicks on a tile with 0 arrows keeps isDone() true")
        void initPicks_zeroArrows_staysDone() {
            OfferTile t = tile('A', true, 0, 0);
            assertTrue(t.isDone());
            t.initPicks();
            assertTrue(t.isDone()); // 0 arrows → still done after init
        }

        @Test
        @DisplayName("initPicks can be called multiple times without side effects")
        void initPicks_idempotentMultipleCalls() {
            OfferTile t = tile('C', false, 1, 0);
            t.initPicks();
            t.initPicks();
            assertFalse(t.isDone()); // picks still available
        }
    }

    // =========================================================================
    // registerPick
    // =========================================================================

    @Nested
    @DisplayName("registerPick")
    class RegisterPickTests {

        // --- branch: upperRow = true ---

        @Test
        @DisplayName("registerPick(true) decrements upRemainingPicks")
        void registerPick_upper_decrementsUp() {
            OfferTile t = tile('C', false, 1, 0);
            assertFalse(t.isDone());
            t.registerPick(true);
            assertTrue(t.isDone()); // up was 1, now 0; down was already 0
        }

        @Test
        @DisplayName("registerPick(true) does NOT affect downRemainingPicks")
        void registerPick_upper_doesNotTouchDown() {
            OfferTile t = tile('E', false, 1, 1);
            t.registerPick(true); // up → 0, down still 1
            assertFalse(t.isDone());
        }

        @Test
        @DisplayName("registerPick(true) twice for tile with 2 up arrows (tile F)")
        void registerPick_upper_tileF_twoArrows() {
            OfferTile t = tile('F', false, 2, 0);
            t.registerPick(true); // up → 1
            assertFalse(t.isDone());
            t.registerPick(true); // up → 0
            assertTrue(t.isDone());
        }

        // --- branch: upperRow = false ---

        @Test
        @DisplayName("registerPick(false) decrements downRemainingPicks")
        void registerPick_lower_decrementsDown() {
            OfferTile t = tile('B', false, 0, 1);
            assertFalse(t.isDone());
            t.registerPick(false);
            assertTrue(t.isDone()); // down was 1, now 0; up was already 0
        }

        @Test
        @DisplayName("registerPick(false) does NOT affect upRemainingPicks")
        void registerPick_lower_doesNotTouchUp() {
            OfferTile t = tile('E', false, 1, 1);
            t.registerPick(false); // down → 0, up still 1
            assertFalse(t.isDone());
        }

        @Test
        @DisplayName("registerPick(false) twice for tile with 2 down arrows (tile D)")
        void registerPick_lower_tileD_twoArrows() {
            OfferTile t = tile('D', false, 0, 2);
            t.registerPick(false); // down → 1
            assertFalse(t.isDone());
            t.registerPick(false); // down → 0
            assertTrue(t.isDone());
        }

        @Test
        @DisplayName("Tile G (2 up, 1 down): needs 3 picks in correct rows to be done")
        void registerPick_tileG_twoUpOneDown() {
            OfferTile t = tile('G', false, 2, 1);
            t.registerPick(true);  // up → 1, down 1 → not done
            assertFalse(t.isDone());
            t.registerPick(true);  // up → 0, down 1 → not done
            assertFalse(t.isDone());
            t.registerPick(false); // down → 0 → done
            assertTrue(t.isDone());
        }
    }

    // =========================================================================
    // clearRemainingPicks
    // =========================================================================

    @Nested
    @DisplayName("clearRemainingPicks")
    class ClearRemainingPicksTests {

        // --- branch: upperRow = true ---

        @Test
        @DisplayName("clearRemainingPicks(true) zeroes upRemainingPicks only")
        void clearUp_zeroesUpOnly() {
            OfferTile t = tile('E', false, 1, 1);
            // only clear upper: down should still be 1
            t.clearRemainingPicks(true);
            // up is now 0, down is still 1 → NOT done
            assertFalse(t.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(true) on tile with only up arrows → isDone after")
        void clearUp_withDownAlreadyZero_makesDone() {
            OfferTile t = tile('C', false, 1, 0); // down already 0
            t.clearRemainingPicks(true);
            assertTrue(t.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(true) is idempotent when up already zero")
        void clearUp_alreadyZero_staysDone() {
            OfferTile t = tile('B', false, 0, 0);
            t.clearRemainingPicks(true); // up was already 0
            assertTrue(t.isDone());
        }

        // --- branch: upperRow = false ---

        @Test
        @DisplayName("clearRemainingPicks(false) zeroes downRemainingPicks only")
        void clearDown_zeroesDownOnly() {
            OfferTile t = tile('E', false, 1, 1);
            t.clearRemainingPicks(false);
            // down is now 0, up is still 1 → NOT done
            assertFalse(t.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(false) on tile with only down arrows → isDone after")
        void clearDown_withUpAlreadyZero_makesDone() {
            OfferTile t = tile('B', false, 0, 1); // up already 0
            t.clearRemainingPicks(false);
            assertTrue(t.isDone());
        }

        @Test
        @DisplayName("clearRemainingPicks(false) is idempotent when down already zero")
        void clearDown_alreadyZero_staysDone() {
            OfferTile t = tile('A', false, 0, 0);
            t.clearRemainingPicks(false); // down was already 0
            assertTrue(t.isDone());
        }
    }

    // =========================================================================
    // isDone – all 4 boolean-AND branches
    // =========================================================================

    @Nested
    @DisplayName("isDone – all branch combinations")
    class IsDoneTests {

        @Test
        @DisplayName("isDone=true when both up==0 and down==0 (no arrows at all)")
        void isDone_bothZeroFromStart() {
            assertTrue(tile('A', true, 0, 0).isDone());
        }

        @Test
        @DisplayName("isDone=false when up>0 and down==0")
        void isDone_upNonZero_downZero() {
            assertFalse(tile('C', false, 1, 0).isDone());
        }

        @Test
        @DisplayName("isDone=false when up==0 and down>0")
        void isDone_upZero_downNonZero() {
            assertFalse(tile('B', false, 0, 1).isDone());
        }

        @Test
        @DisplayName("isDone=false when both up>0 and down>0")
        void isDone_bothNonZero() {
            assertFalse(tile('E', false, 1, 1).isDone());
        }

        @Test
        @DisplayName("isDone transitions from false to true after all picks are consumed")
        void isDone_transitionFalseToTrue() {
            OfferTile t = tile('E', false, 1, 1);
            assertFalse(t.isDone());
            t.registerPick(true);
            assertFalse(t.isDone());
            t.registerPick(false);
            assertTrue(t.isDone());
        }
    }
}