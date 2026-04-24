//package it.polimi.ingsw.is26am41.Board;
//
//import it.polimi.ingsw.is26am41.Model.Player.Player;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlot;
//import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
//import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTile;
//import it.polimi.ingsw.is26am41.Model.Enums.Totem;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@DisplayName("TurnOrderTile")
//class TurnOrderTileTest {
//
//    // -------------------------------------------------------------------------
//    // Helpers
//    // -------------------------------------------------------------------------
//
//    private Player makePlayer(String name) {
//        return new Player(name, Totem.RED);
//    }
//
//    private TurnOrderSlot makeSlot(int ham, int pp) {
//        return new TurnOrderSlot(ham, pp);
//    }
//
//    // -------------------------------------------------------------------------
//    // Fixture: 3-player TurnOrderTile (from JSON)
//    // slot1: ham=2 pp=0 | slot2: ham=0 pp=0 | slot3: ham=-1 pp=-2
//    // -------------------------------------------------------------------------
//
//    private TurnOrderTile tile;
//    private List<TurnOrderSlotInterface> slots;
//    private Player p1, p2, p3;
//
//    @BeforeEach
//    void setUp() {
//        p1 = makePlayer("Alice");
//        p2 = makePlayer("Bob");
//        p3 = makePlayer("Carol");
//
//        slots = new ArrayList<>(Arrays.asList(
//                makeSlot(2, 0),
//                makeSlot(0, 0),
//                makeSlot(-1, -2)
//        ));
//        tile = new TurnOrderTile(slots);
//    }
//
//    // =========================================================================
//    // Constructor
//    // =========================================================================
//
//    @Nested
//    @DisplayName("Constructor")
//    class ConstructorTests {
//
//        @Test
//        @DisplayName("getSlots returns the list passed at construction")
//        void getSlots_returnsGivenList() {
//            assertSame(slots, tile.getSlots());
//        }
//
//        @Test
//        @DisplayName("getSlots has the correct number of slots")
//        void getSlots_correctSize() {
//            assertEquals(3, tile.getSlots().size());
//        }
//
//        @Test
//        @DisplayName("All slots are free immediately after construction")
//        void allSlotsFree_afterConstruction() {
//            assertTrue(tile.areAllSlotsFree());
//        }
//    }
//
//    // =========================================================================
//    // getOrder
//    // =========================================================================
//
//    @Nested
//    @DisplayName("getOrder")
//    class GetOrderTests {
//
//        @Test
//        @DisplayName("Returns empty list when no slot is occupied (all isBusy=false)")
//        void getOrder_empty_allFree() {
//            assertTrue(tile.getOrder().isEmpty());
//        }
//
//        @Test
//        @DisplayName("Returns single player when only one slot is occupied")
//        void getOrder_onePlayer() {
//            slots.get(1).setPlayer(p2);
//            ArrayList<PlayerInterface> order = tile.getOrder();
//            assertEquals(1, order.size());
//            assertSame(p2, order.get(0));
//        }
//
//        @Test
//        @DisplayName("Returns players in top-to-bottom order (determines next-round order)")
//        void getOrder_topToBottom() {
//            slots.get(0).setPlayer(p1);
//            slots.get(1).setPlayer(p2);
//            slots.get(2).setPlayer(p3);
//            ArrayList<PlayerInterface> order = tile.getOrder();
//            assertEquals(3, order.size());
//            assertSame(p1, order.get(0));
//            assertSame(p2, order.get(1));
//            assertSame(p3, order.get(2));
//        }
//
//        @Test
//        @DisplayName("Skips free slots: non-consecutive occupancy preserves order")
//        void getOrder_skipsEmptySlots() {
//            slots.get(0).setPlayer(p1);
//            slots.get(2).setPlayer(p3); // slot 1 is free
//            ArrayList<PlayerInterface> order = tile.getOrder();
//            assertEquals(2, order.size());
//            assertSame(p1, order.get(0));
//            assertSame(p3, order.get(1));
//        }
//
//        @Test
//        @DisplayName("After clearing a slot the player is removed from order")
//        void getOrder_afterClear_playerAbsent() {
//            slots.get(0).setPlayer(p1);
//            slots.get(0).clearOrderSlot();
//            assertTrue(tile.getOrder().isEmpty());
//        }
//    }
//
//    // =========================================================================
//    // getSlotByPlayer
//    // =========================================================================
//
//    @Nested
//    @DisplayName("getSlotByPlayer")
//    class GetSlotByPlayerTests {
//
//        @Test
//        @DisplayName("Returns the correct slot for a player in the first slot")
//        void found_firstSlot() {
//            slots.get(0).setPlayer(p1);
//            assertSame(slots.get(0), tile.getSlotByPlayer(p1));
//        }
//
//        @Test
//        @DisplayName("Returns the correct slot for a player in a middle slot")
//        void found_middleSlot() {
//            slots.get(1).setPlayer(p2);
//            assertSame(slots.get(1), tile.getSlotByPlayer(p2));
//        }
//
//        @Test
//        @DisplayName("Returns the correct slot for a player in the last slot")
//        void found_lastSlot() {
//            slots.get(2).setPlayer(p3);
//            assertSame(slots.get(2), tile.getSlotByPlayer(p3));
//        }
//
//        @Test
//        @DisplayName("Throws IllegalStateException when the player is not on any slot (throw path)")
//        void notFound_throws() {
//            assertThrows(IllegalStateException.class,
//                    () -> tile.getSlotByPlayer(p1));
//        }
//
//        @Test
//        @DisplayName("Throws after the player's slot has been cleared")
//        void cleared_throws() {
//            slots.get(0).setPlayer(p1);
//            slots.get(0).clearOrderSlot();
//            assertThrows(IllegalStateException.class,
//                    () -> tile.getSlotByPlayer(p1));
//        }
//
//        @Test
//        @DisplayName("Throws on tile with no slots at all")
//        void emptyTile_throws() {
//            TurnOrderTile empty = new TurnOrderTile(new ArrayList<>());
//            assertThrows(IllegalStateException.class,
//                    () -> empty.getSlotByPlayer(p1));
//        }
//
//        @Test
//        @DisplayName("Busy slot with a different player is skipped (isBusy true, equals false)")
//        void busySlot_wrongPlayer_skipped() {
//            slots.get(0).setPlayer(p1);      // busy, but not p2
//            assertThrows(IllegalStateException.class,
//                    () -> tile.getSlotByPlayer(p2));
//        }
//    }
//
//    // =========================================================================
//    // areAllSlotsFree
//    // =========================================================================
//
//    @Nested
//    @DisplayName("areAllSlotsFree")
//    class AreAllSlotsFreeTests {
//
//        @Test
//        @DisplayName("Returns true when all slots are free (no early-return path)")
//        void allFree_returnsTrue() {
//            assertTrue(tile.areAllSlotsFree());
//        }
//
//        @Test
//        @DisplayName("Returns false immediately when first slot is busy (early-return path)")
//        void firstBusy_returnsFalse() {
//            slots.get(0).setPlayer(p1);
//            assertFalse(tile.areAllSlotsFree());
//        }
//
//        @Test
//        @DisplayName("Returns false when only the last slot is busy")
//        void lastBusy_returnsFalse() {
//            slots.get(2).setPlayer(p3);
//            assertFalse(tile.areAllSlotsFree());
//        }
//
//        @Test
//        @DisplayName("Returns false when all slots are busy")
//        void allBusy_returnsFalse() {
//            slots.get(0).setPlayer(p1);
//            slots.get(1).setPlayer(p2);
//            slots.get(2).setPlayer(p3);
//            assertFalse(tile.areAllSlotsFree());
//        }
//
//        @Test
//        @DisplayName("Returns true again after all slots are cleared")
//        void afterClearAll_returnsTrue() {
//            slots.get(0).setPlayer(p1);
//            slots.get(0).clearOrderSlot();
//            assertTrue(tile.areAllSlotsFree());
//        }
//
//        @Test
//        @DisplayName("Empty tile (no slots) returns true (vacuous truth)")
//        void emptyTile_returnsTrue() {
//            TurnOrderTile empty = new TurnOrderTile(new ArrayList<>());
//            assertTrue(empty.areAllSlotsFree());
//        }
//    }
//
//    // =========================================================================
//    // setInFirstFreeSlot
//    // =========================================================================
//
//    @Nested
//    @DisplayName("setInFirstFreeSlot")
//    class SetInFirstFreeSlotTests {
//
//        @Test
//        @DisplayName("Places player in the first (topmost) free slot")
//        void placesInFirstSlot_whenAllFree() {
//            tile.setInFirstFreeSlot(p1);
//            assertSame(p1, slots.get(0).getPlayer());
//            assertTrue(slots.get(0).isBusy());
//        }
//
//        @Test
//        @DisplayName("Skips already-busy slots and places in the next free one")
//        void skipsBusySlot_placesInNext() {
//            slots.get(0).setPlayer(p1); // slot 0 busy
//            tile.setInFirstFreeSlot(p2); // should land on slot 1
//            assertSame(p2, slots.get(1).getPlayer());
//        }
//
//        @Test
//        @DisplayName("Places player in the last slot when first two are busy")
//        void skipsFirstTwo_placesInLast() {
//            slots.get(0).setPlayer(p1);
//            slots.get(1).setPlayer(p2);
//            tile.setInFirstFreeSlot(p3); // only slot 2 is free
//            assertSame(p3, slots.get(2).getPlayer());
//        }
//
//        @Test
//        @DisplayName("Only the target slot becomes busy; others remain unchanged")
//        void onlyTargetSlotBecomesBusy() {
//            tile.setInFirstFreeSlot(p1);
//            assertTrue(slots.get(0).isBusy());
//            assertFalse(slots.get(1).isBusy());
//            assertFalse(slots.get(2).isBusy());
//        }
//
//        @Test
//        @DisplayName("Throws IllegalStateException when all slots are busy (throw path)")
//        void allBusy_throws() {
//            slots.get(0).setPlayer(p1);
//            slots.get(1).setPlayer(p2);
//            slots.get(2).setPlayer(p3);
//            assertThrows(IllegalStateException.class,
//                    () -> tile.setInFirstFreeSlot(new Player("Dave", Totem.BLUE)));
//        }
//
//        @Test
//        @DisplayName("Throws on empty tile (no slots at all)")
//        void emptyTile_throws() {
//            TurnOrderTile empty = new TurnOrderTile(new ArrayList<>());
//            assertThrows(IllegalStateException.class,
//                    () -> empty.setInFirstFreeSlot(p1));
//        }
//
//        @Test
//        @DisplayName("After clear, setInFirstFreeSlot reuses the cleared slot")
//        void afterClear_slotIsReused() {
//            tile.setInFirstFreeSlot(p1);
//            slots.get(0).clearOrderSlot(); // free slot 0 again
//            tile.setInFirstFreeSlot(p2);   // should land on slot 0 again
//            assertSame(p2, slots.get(0).getPlayer());
//        }
//
//        @Test
//        @DisplayName("Three consecutive placements fill all slots in order")
//        void threeConsecutivePlacements_fillAllSlots() {
//            tile.setInFirstFreeSlot(p1);
//            tile.setInFirstFreeSlot(p2);
//            tile.setInFirstFreeSlot(p3);
//            assertSame(p1, slots.get(0).getPlayer());
//            assertSame(p2, slots.get(1).getPlayer());
//            assertSame(p3, slots.get(2).getPlayer());
//            assertFalse(tile.areAllSlotsFree());
//        }
//
//        // --- game-rule scenarios ---
//
//        @Test
//        @DisplayName("Rule – 2-player tile: two placements then throws on third")
//        void twoPlayerTile_thirdPlacementThrows() {
//            List<TurnOrderSlotInterface> twoSlots = new ArrayList<>(Arrays.asList(
//                    makeSlot(1, 0), makeSlot(-1, -2)
//            ));
//            TurnOrderTile twoPlayerTile = new TurnOrderTile(twoSlots);
//
//            twoPlayerTile.setInFirstFreeSlot(p1);
//            twoPlayerTile.setInFirstFreeSlot(p2);
//            assertThrows(IllegalStateException.class,
//                    () -> twoPlayerTile.setInFirstFreeSlot(p3));
//        }
//
//        @Test
//        @DisplayName("Rule – 5-player tile: five placements fill all slots, sixth throws")
//        void fivePlayerTile_sixthPlacementThrows() {
//            List<TurnOrderSlotInterface> fiveSlots = new ArrayList<>(Arrays.asList(
//                    makeSlot(3, 0), makeSlot(1, 0), makeSlot(0, 0),
//                    makeSlot(0, 0), makeSlot(-1, -2)
//            ));
//            TurnOrderTile fiveTile = new TurnOrderTile(fiveSlots);
//
//            Player[] players = {
//                    makePlayer("P1"), makePlayer("P2"), makePlayer("P3"),
//                    makePlayer("P4"), makePlayer("P5")
//            };
//            for (Player p : players) fiveTile.setInFirstFreeSlot(p);
//
//            assertThrows(IllegalStateException.class,
//                    () -> fiveTile.setInFirstFreeSlot(makePlayer("P6")));
//        }
//    }
//
//    // =========================================================================
//    // getSlots
//    // =========================================================================
//
//    @Nested
//    @DisplayName("getSlots")
//    class GetSlotsTests {
//
//        @Test
//        @DisplayName("getSlots size matches the number of players")
//        void getSlots_correctSize() {
//            assertEquals(3, tile.getSlots().size());
//        }
//
//        @Test
//        @DisplayName("getSlots elements are in the same order as construction list")
//        void getSlots_preservesOrder() {
//            List<TurnOrderSlotInterface> s = tile.getSlots();
//            assertSame(slots.get(0), s.get(0));
//            assertSame(slots.get(1), s.get(1));
//            assertSame(slots.get(2), s.get(2));
//        }
//
//        @Test
//        @DisplayName("Mutations via getSlots() are reflected by other methods")
//        void getSlots_liveView() {
//            tile.getSlots().get(0).setPlayer(p1);
//            // getOrder now sees the change
//            assertEquals(1, tile.getOrder().size());
//        }
//    }
//}