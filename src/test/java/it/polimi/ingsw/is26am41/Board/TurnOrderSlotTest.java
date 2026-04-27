//package it.polimi.ingsw.is26am41.Board;
//
//import it.polimi.ingsw.is26am41.Model.Player.Player;
//import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlot;
//import it.polimi.ingsw.is26am41.Model.Enums.Totem;
//
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@DisplayName("TurnOrderSlot")
//class TurnOrderSlotTest {
//
//    // -------------------------------------------------------------------------
//    // Helper
//    // -------------------------------------------------------------------------
//
//    private Player makePlayer(String name) {
//        return new Player(name, Totem.RED);
//    }
//
//    // =========================================================================
//    // Constructor & getters
//    // =========================================================================
//
//    @Nested
//    @DisplayName("Constructor and getters")
//    class ConstructorTests {
//
//        @Test
//        @DisplayName("getFood returns the ham value passed at construction")
//        void getHam_positive() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            assertEquals(2, slot.getFood());
//        }
//
//        @Test
//        @DisplayName("getFood returns negative value correctly (last-slot penalty)")
//        void getHam_negative() {
//            TurnOrderSlot slot = new TurnOrderSlot(-1, -2);
//            assertEquals(-1, slot.getFood());
//        }
//
//        @Test
//        @DisplayName("getFood returns 0 for middle-position slots")
//        void getHam_zero() {
//            TurnOrderSlot slot = new TurnOrderSlot(0, 0);
//            assertEquals(0, slot.getFood());
//        }
//
//        @Test
//        @DisplayName("getPP returns the pp value passed at construction")
//        void getPP_positive() {
//            TurnOrderSlot slot = new TurnOrderSlot(0, 3);
//            assertEquals(3, slot.getPP());
//        }
//
//        @Test
//        @DisplayName("getPP returns negative value correctly (last-slot -2 PP)")
//        void getPP_negative() {
//            TurnOrderSlot slot = new TurnOrderSlot(-1, -2);
//            assertEquals(-2, slot.getPP());
//        }
//
//        @Test
//        @DisplayName("getPP returns 0 for slots with no PP bonus or penalty")
//        void getPP_zero() {
//            TurnOrderSlot slot = new TurnOrderSlot(1, 0);
//            assertEquals(0, slot.getPP());
//        }
//
//        @Test
//        @DisplayName("isBusy is false immediately after construction")
//        void isBusy_initiallyFalse() {
//            assertFalse(new TurnOrderSlot(0, 0).isBusy());
//        }
//
//        @Test
//        @DisplayName("getPlayer returns null immediately after construction")
//        void getPlayer_initiallyNull() {
//            assertNull(new TurnOrderSlot(1, 0).getPlayer());
//        }
//
//        // --- All slot configurations from JSON (2-to-5 players) ---
//
//        @Test
//        @DisplayName("2-player slot 1: ham=1, pp=0")
//        void twoPlayer_slot1() {
//            TurnOrderSlot s = new TurnOrderSlot(1, 0);
//            assertEquals(1, s.getFood());
//            assertEquals(0, s.getPP());
//        }
//
//        @Test
//        @DisplayName("2-player slot 2 (last): ham=-1, pp=-2")
//        void twoPlayer_slot2_last() {
//            TurnOrderSlot s = new TurnOrderSlot(-1, -2);
//            assertEquals(-1, s.getFood());
//            assertEquals(-2, s.getPP());
//        }
//
//        @Test
//        @DisplayName("3-player slot 1: ham=2, pp=0")
//        void threePlayer_slot1() {
//            TurnOrderSlot s = new TurnOrderSlot(2, 0);
//            assertEquals(2, s.getFood());
//        }
//
//        @Test
//        @DisplayName("5-player slot 1: ham=3, pp=0")
//        void fivePlayer_slot1() {
//            TurnOrderSlot s = new TurnOrderSlot(3, 0);
//            assertEquals(3, s.getFood());
//        }
//    }
//
//    // =========================================================================
//    // setPlayer
//    // =========================================================================
//
//    @Nested
//    @DisplayName("setPlayer")
//    class SetPlayerTests {
//
//        @Test
//        @DisplayName("setPlayer sets isBusy to true")
//        void setPlayer_marksBusy() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            slot.setPlayer(makePlayer("Alice"));
//            assertTrue(slot.isBusy());
//        }
//
//        @Test
//        @DisplayName("setPlayer stores the exact player reference")
//        void setPlayer_storesReference() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            Player p = makePlayer("Bob");
//            slot.setPlayer(p);
//            assertSame(p, slot.getPlayer());
//        }
//
//        @Test
//        @DisplayName("setPlayer with null stores null but still marks busy")
//        void setPlayer_null_stillBusy() {
//            TurnOrderSlot slot = new TurnOrderSlot(0, 0);
//            slot.setPlayer(null);
//            assertTrue(slot.isBusy());
//            assertNull(slot.getPlayer());
//        }
//
//        @Test
//        @DisplayName("setPlayer twice overwrites the previous player")
//        void setPlayer_twice_overwritesPrevious() {
//            TurnOrderSlot slot = new TurnOrderSlot(1, 0);
//            Player p1 = makePlayer("Alice");
//            Player p2 = makePlayer("Bob");
//            slot.setPlayer(p1);
//            slot.setPlayer(p2);
//            assertSame(p2, slot.getPlayer());
//            assertTrue(slot.isBusy());
//        }
//    }
//
//    // =========================================================================
//    // clearOrderSlot
//    // =========================================================================
//
//    @Nested
//    @DisplayName("clearOrderSlot")
//    class ClearOrderSlotTests {
//
//        @Test
//        @DisplayName("clearOrderSlot sets isBusy to false")
//        void clear_notBusy() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            slot.setPlayer(makePlayer("Alice"));
//            slot.clearOrderSlot();
//            assertFalse(slot.isBusy());
//        }
//
//        @Test
//        @DisplayName("clearOrderSlot sets player to null")
//        void clear_playerNull() {
//            TurnOrderSlot slot = new TurnOrderSlot(0, 0);
//            slot.setPlayer(makePlayer("Bob"));
//            slot.clearOrderSlot();
//            assertNull(slot.getPlayer());
//        }
//
//        @Test
//        @DisplayName("clearOrderSlot on a never-occupied slot is idempotent")
//        void clear_neverOccupied_idempotent() {
//            TurnOrderSlot slot = new TurnOrderSlot(1, 0);
//            slot.clearOrderSlot(); // slot was never set
//            assertFalse(slot.isBusy());
//            assertNull(slot.getPlayer());
//        }
//
//        @Test
//        @DisplayName("clearOrderSlot called twice is idempotent")
//        void clear_twice_idempotent() {
//            TurnOrderSlot slot = new TurnOrderSlot(0, 0);
//            slot.setPlayer(makePlayer("Carol"));
//            slot.clearOrderSlot();
//            slot.clearOrderSlot();
//            assertFalse(slot.isBusy());
//            assertNull(slot.getPlayer());
//        }
//
//        @Test
//        @DisplayName("Slot can be reused after clear: setPlayer works again")
//        void clear_thenReset_worksNormally() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            Player p1 = makePlayer("Alice");
//            Player p2 = makePlayer("Bob");
//
//            slot.setPlayer(p1);
//            slot.clearOrderSlot();
//
//            slot.setPlayer(p2); // re-use for next round
//            assertTrue(slot.isBusy());
//            assertSame(p2, slot.getPlayer());
//        }
//    }
//
//    // =========================================================================
//    // ham and PP values do not change after construction (immutability)
//    // =========================================================================
//
//    @Nested
//    @DisplayName("ham and PP are immutable")
//    class ImmutabilityTests {
//
//        @Test
//        @DisplayName("getFood returns same value before and after setPlayer")
//        void ham_unchangedBySetPlayer() {
//            TurnOrderSlot slot = new TurnOrderSlot(2, 0);
//            slot.setPlayer(makePlayer("Dave"));
//            assertEquals(2, slot.getFood());
//        }
//
//        @Test
//        @DisplayName("getPP returns same value before and after clearOrderSlot")
//        void pp_unchangedByClear() {
//            TurnOrderSlot slot = new TurnOrderSlot(-1, -2);
//            slot.setPlayer(makePlayer("Eve"));
//            slot.clearOrderSlot();
//            assertEquals(-2, slot.getPP());
//        }
//    }
//}